package nhom11.nova.service.impl;

import lombok.extern.slf4j.Slf4j;
import nhom11.nova.dto.ai.CartAddedItem;
import nhom11.nova.dto.ai.ChatHistoryMessage;
import nhom11.nova.dto.ai.ConsultAnswer;
import nhom11.nova.dto.ai.ConsultRequest;
import nhom11.nova.dto.ai.ConsultResponse;
import nhom11.nova.dto.ai.SearchIntent;
import nhom11.nova.dto.variant.VariantResponse;
import nhom11.nova.entity.Product;
import nhom11.nova.enums.ProductStatus;
import nhom11.nova.exception.AppException;
import nhom11.nova.repository.ProductRepository;
import nhom11.nova.service.CartService;
import nhom11.nova.service.ConsultService;
import nhom11.nova.service.ProductSearchService;
import nhom11.nova.service.ProductVariantService;
import nhom11.nova.tracking.config.TrackingEvents;
import nhom11.nova.tracking.service.TrackingService.Interest;
import nhom11.nova.tracking.service.TrackingService;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.MessageType;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.*;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * Trợ lý AI. Mỗi câu hỏi đi qua 2 bước:
 *  1. AI đọc câu hỏi + lịch sử -> SearchIntent (loại ý định, từ khóa, ngân sách, sản phẩm đang nhắc tới...).
 *  2. Backend xử lý theo loại ý định, dữ liệu luôn lấy từ DB:
 *     SEARCH      : tìm bằng vector search, AI soạn câu tư vấn
 *     TRENDING    : top sản phẩm được quan tâm nhất của cả cửa hàng (điểm user tracking: xem 1, thêm giỏ 3, mua 5)
 *     RANK_VIEWS  : xếp hạng điểm quan tâm TRONG các sản phẩm đã giới thiệu ("cái nào được quan tâm nhất trong đó")
 *     ADD_TO_CART : thêm sản phẩm vào giỏ qua CartService (hỏi lại khi chưa rõ sản phẩm / phiên bản),
 *                   đồng thời ghi sự kiện ADD_TO_CART (source = ai)
 * Lịch sử lưu kèm id sản phẩm ([Sản phẩm đã giới thiệu: id=...]) để lượt sau tham chiếu được.
 * Khóa lịch sử = email + "|" + conversationId: mỗi người chỉ đọc / ghi được hội thoại của chính mình.
 */
@Slf4j
@Service
public class ConsultServiceImpl implements ConsultService {

    private static final int MAX_QUANTITY = 5;
    private static final int MAX_PRODUCTS_PER_ADD = 3;
    private static final int RANK_DAYS = 30;
    private static final int TRENDING_DAYS = 7;
    private static final String SHOWN_TAG = "[Sản phẩm đã giới thiệu: ";
    private static final String PENDING_TAG = "[Chờ chọn phiên bản: ";
    private static final Pattern ID_PATTERN = Pattern.compile("id=([0-9a-fA-F-]{36})");

    private final ChatClient chatClient;
    private final ProductSearchService searchService;
    private final ChatMemory chatMemory;
    private final TrackingService trackingService;
    private final CartService cartService;
    private final ProductRepository productRepository;
    private final ProductVariantService variantService;

    public ConsultServiceImpl(ChatClient.Builder builder, ProductSearchService searchService, ChatMemory chatMemory,
                              TrackingService trackingService,
                              CartService cartService, ProductRepository productRepository,
                              ProductVariantService variantService) {
        this.chatClient = builder.build();
        this.searchService = searchService;
        this.chatMemory = chatMemory;
        this.trackingService = trackingService;
        this.cartService = cartService;
        this.productRepository = productRepository;
        this.variantService = variantService;
    }

    @Override
    public ConsultResponse consult(ConsultRequest req, String email) {
        String message = req.message();
        boolean useMemory = req.conversationId() != null && !req.conversationId().isBlank();
        String cid = useMemory ? memoryKey(email, req.conversationId()) : null;

        // 0. Đọc lịch sử hội thoại (rỗng nếu FE không gửi conversationId)
        String historyText = useMemory
                ? chatMemory.get(cid).stream()
                .map(m -> m.getMessageType() + ": " + m.getText())
                .collect(Collectors.joining("\n"))
                : "";
        String historyBlock = historyText.isBlank() ? "" : "Lịch sử hội thoại:\n" + historyText + "\n\n";

        // 1. Hiểu câu hỏi (có xét lịch sử)
        SearchIntent intent = understand(historyBlock, message);
        String type = intent.intentType() == null ? "SEARCH" : intent.intentType().trim().toUpperCase(Locale.ROOT);
        List<UUID> refs = validRefs(intent.refProductIds(), historyText);
        log.info("intent: type={}, searchText='{}', maxPrice={}, refs={}, qty={}, variant='{}'",
                type, intent.searchText(), intent.maxPrice(), refs, intent.quantity(), intent.variantHint());

        // 2. Xử lý theo ý định
        Reply reply = switch (type) {
            case "ADD_TO_CART" -> addToCart(email, intent, refs, message);
            case "RANK_VIEWS" -> refs.isEmpty()
                    ? recommend(intent, true, historyBlock, message)
                    : rankInterest(refs);
            case "TRENDING" -> recommend(intent, true, historyBlock, message);
            default -> recommend(intent, false, historyBlock, message);
        };
        remember(cid, useMemory, message, reply.memoryText());
        return reply.body();
    }

    // ===================== 1. Hiểu câu hỏi =====================

    private SearchIntent understand(String historyBlock, String message) {
        return chatClient.prompt()
                .system("""
                Bạn xử lý câu hỏi của khách tại cửa hàng thiết bị điện tử. Trả về:
                - intentType:
                    "ADD_TO_CART" nếu khách muốn thêm / cho vào giỏ / mua / lấy sản phẩm. Nếu lượt trước trợ lý hỏi
                                  chọn phiên bản ([Chờ chọn phiên bản: ...]) và khách trả lời bằng tên phiên bản thì cũng là ADD_TO_CART;
                    "RANK_VIEWS"  nếu khách hỏi trong những sản phẩm ĐÃ ĐƯỢC GIỚI THIỆU trước đó, cái nào được xem /
                                  quan tâm / mua nhiều nhất (vd "cái nào được xem nhiều nhất trong những sản phẩm đó");
                    "TRENDING"    nếu khách hỏi sản phẩm hot, bán chạy, được quan tâm / xem nhiều nhất của cửa hàng nói chung;
                    "SEARCH"      cho các trường hợp còn lại.
                - searchText: viết lại nhu cầu thành một cụm tiếng Việt chuẩn: sửa lỗi chính tả, thêm dấu,
                  nêu rõ loại sản phẩm và thương hiệu, kèm 1-3 từ đồng nghĩa. KHÔNG đưa ngân sách vào searchText.
                  Ví dụ: "dien thoai iphone" -> "điện thoại iPhone, smartphone".
                  Với ADD_TO_CART: tên sản phẩm khách muốn thêm (nếu khách nêu tên).
                - maxPrice: ngân sách tối đa tính bằng VND (20 triệu = 20000000), null nếu không nêu.
                - refProductIds: id của các sản phẩm khách đang nhắc tới, COPY NGUYÊN VĂN từ các dòng
                  [Sản phẩm đã giới thiệu: id=...] hoặc [Chờ chọn phiên bản: id=...] trong lịch sử.
                  "những sản phẩm đó / các máy trên" = mọi sản phẩm của lần giới thiệu gần nhất;
                  "máy thứ hai" = sản phẩm thứ 2 của lần giới thiệu gần nhất; khách nêu tên thì chọn sản phẩm trùng tên.
                  Không nhắc tới sản phẩm nào trong lịch sử thì để mảng rỗng. Tuyệt đối không bịa id.
                - quantity: số lượng khách muốn thêm vào giỏ, mặc định 1.
                - variantHint: phiên bản khách nêu (vd "16GB/512GB", "màu đen"), null nếu không nêu.
                Nếu có lịch sử hội thoại, hãy hiểu câu mới trong ngữ cảnh đó và viết searchText, maxPrice
                thành câu ĐỘC LẬP, đủ ý, kể cả khi khách nói "loại rẻ hơn", "cái đó", "máy thứ hai"
                (ví dụ "rẻ hơn" nghĩa là maxPrice thấp hơn giá sản phẩm vừa được giới thiệu).
                Nếu câu mới đổi chủ đề thì bỏ qua lịch sử.
                """)
                .user(historyBlock + "Câu hỏi mới: " + message)
                .call()
                .entity(SearchIntent.class);
    }

    /** Chỉ nhận id hợp lệ VÀ có thật trong lịch sử (chặn AI bịa id). Giữ thứ tự, bỏ trùng. */
    private List<UUID> validRefs(List<String> raw, String historyText) {
        if (raw == null || raw.isEmpty() || historyText.isBlank()) return List.of();
        return raw.stream()
                .filter(Objects::nonNull)
                .map(String::trim)
                .filter(s -> historyText.contains("id=" + s))
                .map(s -> {
                    try { return UUID.fromString(s); } catch (Exception e) { return null; }
                })
                .filter(Objects::nonNull)
                .distinct()
                .toList();
    }

    // ===================== SEARCH / TRENDING =====================

    private Reply recommend(SearchIntent intent, boolean trending, String historyBlock, String message) {
        Map<UUID, Interest> stats = new HashMap<>();
        List<Product> products;
        if (trending) {
            // Chỉ giới thiệu sản phẩm đã có người quan tâm (bỏ sản phẩm bù điểm 0)
            products = trackingService.trending(TRENDING_DAYS, 5, intent.maxPrice(), null).stream()
                    .filter(t -> t.stats().score() > 0)
                    .peek(t -> stats.put(t.product().getProductId(), t.stats()))
                    .map(TrackingService.Trending::product)
                    .toList();
        } else {
            products = searchService.search(intent.searchText(), intent.maxPrice());
        }
        if (products.isEmpty()) {
            String answer = trending
                    ? "Hiện chưa có đủ dữ liệu về sản phẩm được quan tâm."
                    : "Hiện chưa có sản phẩm phù hợp với yêu cầu của bạn.";
            return new Reply(new ConsultResponse(answer, List.of()), answer);
        }

        String context = products.stream()
                .map(p -> "- id=" + p.getProductId() + " | " + p.getName()
                        + " | giá: " + p.getPrice() + " VND | còn " + p.getStock()
                        + (stats.containsKey(p.getProductId()) ? " | " + interestText(stats.get(p.getProductId())) : ""))
                .collect(Collectors.joining("\n"));
        List<UUID> allIds = products.stream().map(Product::getProductId).toList();

        try {
            ConsultAnswer result = chatClient.prompt()
                    .system("""
                    Bạn là tư vấn viên NOVATECH. Chỉ giới thiệu sản phẩm có trong danh sách, không bịa sản phẩm hay thông số.
                    Trả về:
                    - answer: câu trả lời ngắn gọn bằng tiếng Việt.
                    - productIds: CHỈ id của những sản phẩm bạn đã nhắc trong answer, copy nguyên văn từ danh sách.
                      Nếu không sản phẩm nào phù hợp thì để mảng rỗng.
                    """)
                    .user(historyBlock + "Câu hỏi: " + message
                            + (trending ? "\n(Danh sách xếp theo điểm quan tâm của khách hàng " + TRENDING_DAYS + " ngày qua, sản phẩm đầu là được quan tâm nhất."
                                    + " Điểm: mỗi khách xem = 1, thêm giỏ = 3, mua = 5. Có thể nêu số người xem / thêm giỏ / mua.)" : "")
                            + "\n\nDanh sách sản phẩm:\n" + context)
                    .call()
                    .entity(ConsultAnswer.class);

            List<UUID> picked = result.productIds() == null ? List.of() :
                    result.productIds().stream()
                            .map(s -> {
                                try { return UUID.fromString(s.trim()); } catch (Exception e) { return null; }
                            })
                            .filter(allIds::contains)
                            .distinct()
                            .toList();
            List<Product> shown = products.stream().filter(p -> picked.contains(p.getProductId())).toList();
            return new Reply(new ConsultResponse(result.answer(), picked), result.answer() + shownTag(shown));

        } catch (Exception e) {
            log.warn("Soạn câu trả lời lỗi: {}", e.getMessage());
            String answer = "Mình tìm được các sản phẩm sau:\n" + products.stream()
                    .map(p -> "- " + p.getName() + " (" + money(p.getPrice()) + ")")
                    .collect(Collectors.joining("\n"));
            return new Reply(new ConsultResponse(answer, allIds), answer + shownTag(products));
        }
    }

    // ===================== RANK_VIEWS =====================

    /** Xếp hạng điểm quan tâm (30 ngày) trong các sản phẩm khách đang nhắc tới. */
    private Reply rankInterest(List<UUID> refs) {
        List<Product> products = findInOrder(refs);
        if (products.isEmpty()) {
            String answer = "Các sản phẩm bạn nhắc tới hiện không còn trên hệ thống.";
            return new Reply(new ConsultResponse(answer, List.of()), answer);
        }
        Map<String, Interest> stats = trackingService.interest(RANK_DAYS,
                        products.stream().map(p -> p.getProductId().toString()).toList(), 0).stream()
                .collect(Collectors.toMap(Interest::productId, i -> i));
        Function<Product, Interest> of = p ->
                stats.getOrDefault(p.getProductId().toString(), Interest.empty(p.getProductId().toString()));
        List<Product> sorted = products.stream()
                .sorted(Comparator.comparingLong((Product p) -> of.apply(p).score())
                        .thenComparingLong(p -> of.apply(p).viewers()).reversed())
                .toList();

        Interest top = of.apply(sorted.get(0));
        StringBuilder sb = new StringBuilder();
        if (top.score() == 0) {
            sb.append("Trong ").append(RANK_DAYS).append(" ngày qua, các sản phẩm này chưa có khách nào xem, thêm giỏ hay mua nên chưa xếp hạng được.");
        } else {
            sb.append("Trong các sản phẩm bạn hỏi, được quan tâm nhất ").append(RANK_DAYS).append(" ngày qua là ")
                    .append(sorted.get(0).getName()).append(" (").append(interestText(top)).append(").\n");
            for (int i = 0; i < sorted.size(); i++) {
                Product p = sorted.get(i);
                sb.append(i + 1).append(". ").append(p.getName()).append(": ").append(interestText(of.apply(p))).append("\n");
            }
            sb.append("(Điểm quan tâm: mỗi khách xem = 1, thêm giỏ = 3, mua = 5 điểm.)");
        }
        String answer = sb.toString().trim();
        List<UUID> ids = sorted.stream().map(Product::getProductId).toList();
        return new Reply(new ConsultResponse(answer, ids), answer + shownTag(sorted));
    }

    private static String interestText(Interest i) {
        return "điểm " + i.score() + ": " + i.viewers() + " người xem, " + i.cartAdders() + " người thêm giỏ, "
                + i.buyers() + " người mua";
    }

    // ===================== ADD_TO_CART =====================

    private Reply addToCart(String email, SearchIntent intent, List<UUID> refs, String message) {
        if (email == null || email.isBlank()) {
            String answer = "Bạn cần đăng nhập để mình thêm sản phẩm vào giỏ.";
            return new Reply(new ConsultResponse(answer, List.of()), answer);
        }

        List<Product> targets = findInOrder(refs);
        if (targets.isEmpty()) {
            // Khách nêu tên nhưng không trỏ tới sản phẩm đã giới thiệu -> tìm theo tên
            List<Product> found = isBlank(intent.searchText()) ? List.of()
                    : searchService.search(intent.searchText(), intent.maxPrice());
            String msg = message.toLowerCase(Locale.ROOT);
            List<Product> exact = found.stream()
                    .filter(p -> msg.contains(p.getName().toLowerCase(Locale.ROOT)))
                    .toList();
            if (exact.size() == 1) {
                targets = exact;
            } else if (found.isEmpty()) {
                String answer = "Mình chưa xác định được sản phẩm bạn muốn thêm. Bạn cho mình biết tên sản phẩm nhé.";
                return new Reply(new ConsultResponse(answer, List.of()), answer);
            } else {
                // Không đoán: hỏi lại và hiện thẻ sản phẩm để khách chọn
                String answer = "Bạn muốn thêm sản phẩm nào vào giỏ? Mình tìm được:\n" + found.stream()
                        .map(p -> "- " + p.getName() + " (" + money(p.getPrice()) + ")")
                        .collect(Collectors.joining("\n"))
                        + "\nBạn chỉ cần nói tên hoặc thứ tự sản phẩm.";
                List<UUID> ids = found.stream().map(Product::getProductId).toList();
                return new Reply(new ConsultResponse(answer, ids), answer + shownTag(found));
            }
        }
        if (targets.size() > MAX_PRODUCTS_PER_ADD) targets = targets.subList(0, MAX_PRODUCTS_PER_ADD);

        int asked = intent.quantity() == null || intent.quantity() < 1 ? 1 : intent.quantity();
        int qty = Math.min(asked, MAX_QUANTITY);

        List<CartAddedItem> added = new ArrayList<>();
        List<String> lines = new ArrayList<>();
        List<String> pendingTags = new ArrayList<>();
        List<UUID> pendingIds = new ArrayList<>();
        if (asked > MAX_QUANTITY) {
            lines.add("Mỗi lần mình chỉ thêm tối đa " + MAX_QUANTITY + " sản phẩm, bạn có thể chỉnh số lượng trong giỏ hàng.");
        }

        for (Product p : targets) {
            if (p.getStatus() != ProductStatus.ACTIVE || p.getStock() == null || p.getStock() <= 0) {
                lines.add(p.getName() + " hiện đã hết hàng hoặc ngừng bán.");
                continue;
            }
            VariantResponse variant = null;
            if (p.hasVariants()) {
                List<VariantResponse> variants = variantService.list(p.getProductId(), false);
                List<VariantResponse> inStock = variants.stream()
                        .filter(v -> v.getStock() != null && v.getStock() > 0).toList();
                if (inStock.isEmpty()) {
                    lines.add(p.getName() + " hiện đã hết hàng ở mọi phiên bản.");
                    continue;
                }
                variant = resolveVariant(variants, inStock, intent.variantHint());
                if (variant == null) {
                    lines.add(p.getName() + " có các phiên bản: " + inStock.stream()
                            .map(v -> v.getName() + " (" + money(v.getPrice()) + ", còn " + v.getStock() + ")")
                            .collect(Collectors.joining("; ")) + ". Bạn muốn chọn phiên bản nào?");
                    pendingTags.add("id=" + p.getProductId() + " | " + p.getName() + " | phiên bản: "
                            + inStock.stream().map(VariantResponse::getName).collect(Collectors.joining("; ")));
                    pendingIds.add(p.getProductId());
                    continue;
                }
                if (variant.getStock() == null || variant.getStock() <= 0) {
                    lines.add("Phiên bản " + variant.getName() + " của " + p.getName() + " đã hết hàng.");
                    continue;
                }
            }

            UUID variantId = variant == null ? null : variant.getVariantId();
            String variantName = variant == null ? null : variant.getName();
            int done = 0;
            String error = null;
            for (int i = 0; i < qty; i++) {
                try {
                    cartService.addProductInCart(email, p.getProductId(), variantId);   // mỗi lần +1, đủ mọi kiểm tra tồn kho
                    done++;
                } catch (AppException e) {
                    error = e.getMessage();
                    break;
                }
            }
            String label = p.getName() + (variantName == null ? "" : " (" + variantName + ")");
            if (done > 0) {
                added.add(new CartAddedItem(p.getProductId(), p.getName(), variantId, variantName, done));
                lines.add("Đã thêm " + done + " × " + label + " vào giỏ hàng."
                        + (done < qty ? " Chỉ thêm được " + done + "/" + qty + " vì " + lower(error) + "." : ""));
            } else {
                lines.add("Không thêm được " + label + ": " + lower(error) + ".");
            }
        }

        // User tracking: món AI thêm vào giỏ cũng tính điểm quan tâm như khách tự bấm "Thêm vào giỏ"
        trackingService.recordServerEvent(TrackingEvents.ADD_TO_CART, email,
                added.stream().map(CartAddedItem::productId).toList(), "ai");

        String answer = String.join("\n", lines);
        String memory = answer
                + (pendingTags.isEmpty() ? "" : "\n" + PENDING_TAG + String.join("; ", pendingTags) + "]")
                + shownTag(targets);
        return new Reply(new ConsultResponse(answer, pendingIds, added), memory);
    }

    /**
     * Chọn phiên bản theo lời khách: khớp đúng 1 phiên bản theo tên / thuộc tính -> chọn.
     * Khách không nêu và sản phẩm chỉ có 1 phiên bản -> chọn luôn. Còn lại -> null (hỏi lại khách, không đoán).
     */
    private VariantResponse resolveVariant(List<VariantResponse> all, List<VariantResponse> inStock, String hint) {
        if (!isBlank(hint)) {
            String h = norm(hint);
            List<VariantResponse> exact = all.stream().filter(v -> norm(v.getName()).equals(h)).toList();
            if (exact.size() == 1) return exact.get(0);
            List<String> tokens = Arrays.stream(hint.toLowerCase(Locale.ROOT).split("[\\s/,|+-]+"))
                    .filter(t -> !t.isBlank()).map(this::norm).toList();
            List<VariantResponse> matched = all.stream().filter(v -> {
                String text = norm(v.getName() + " " + (v.getOptions() == null ? "" : String.join(" ", v.getOptions().values())));
                return text.contains(h) || tokens.stream().allMatch(text::contains);
            }).toList();
            if (matched.size() == 1) return matched.get(0);
        }
        return inStock.size() == 1 && all.size() == 1 ? inStock.get(0) : null;
    }

    // ===================== tiện ích =====================

    private List<Product> findInOrder(List<UUID> ids) {
        if (ids.isEmpty()) return List.of();
        Map<UUID, Product> byId = productRepository.findAllById(ids).stream()
                .collect(Collectors.toMap(Product::getProductId, p -> p));
        return ids.stream().map(byId::get).filter(Objects::nonNull).toList();
    }

    /** Dòng ghi vào lịch sử để lượt sau AI biết id của các sản phẩm vừa nhắc tới. */
    private String shownTag(List<Product> products) {
        if (products.isEmpty()) return "";
        return "\n" + SHOWN_TAG + products.stream()
                .map(p -> "id=" + p.getProductId() + " | " + p.getName() + " | " + money(p.getPrice()))
                .collect(Collectors.joining("; ")) + "]";
    }

    private static String money(BigDecimal v) {
        if (v == null) return "chưa có giá";
        return NumberFormat.getNumberInstance(Locale.forLanguageTag("vi-VN")).format(v) + "đ";
    }

    private String norm(String s) {
        return s == null ? "" : s.toLowerCase(Locale.ROOT).replaceAll("[\\s/,|+-]+", "");
    }

    private static boolean isBlank(String s) {
        return s == null || s.isBlank();
    }

    private static String lower(String s) {
        if (isBlank(s)) return "không đủ hàng";
        return Character.toLowerCase(s.charAt(0)) + s.substring(1);
    }

    // ===================== Lịch sử chat =====================

    @Override
    public List<ChatHistoryMessage> history(String conversationId, String email) {
        // Cùng quy tắc với ConsultRequest.conversationId; id lạ thì coi như chưa có lịch sử
        if (isBlank(email) || conversationId == null || !conversationId.matches("^[A-Za-z0-9-]{1,64}$")) return List.of();
        List<Message> messages;
        try {
            messages = chatMemory.get(memoryKey(email, conversationId));
        } catch (Exception e) {
            log.warn("Không đọc được lịch sử {}: {}", conversationId, e.getMessage());
            return List.of();
        }
        List<ChatHistoryMessage> out = new ArrayList<>();
        for (Message m : messages) {
            if (m.getMessageType() == MessageType.USER) {
                out.add(new ChatHistoryMessage("user", m.getText(), List.of()));
            } else if (m.getMessageType() == MessageType.ASSISTANT) {
                out.add(toDisplay(m.getText()));
            }
        }
        return out;
    }

    /** Bỏ các dòng [Sản phẩm đã giới thiệu: ...] / [Chờ chọn phiên bản: ...] khỏi nội dung hiển thị, lấy id để hiện thẻ sản phẩm. */
    private ChatHistoryMessage toDisplay(String memoryText) {
        String text = memoryText == null ? "" : memoryText;
        List<UUID> ids = new ArrayList<>();
        StringBuilder shown = new StringBuilder();
        for (String line : text.split("\n")) {
            if (line.startsWith(SHOWN_TAG)) {
                Matcher mt = ID_PATTERN.matcher(line);
                while (mt.find()) {
                    try { ids.add(UUID.fromString(mt.group(1))); } catch (Exception ignored) { /* bỏ qua id lỗi */ }
                }
            } else if (!line.startsWith(PENDING_TAG)) {
                if (!shown.isEmpty()) shown.append('\n');
                shown.append(line);
            }
        }
        return new ChatHistoryMessage("ai", shown.toString().trim(), ids.stream().distinct().toList());
    }

    private static String memoryKey(String email, String conversationId) {
        return (email == null ? "" : email) + "|" + conversationId;
    }

    // Lỗi ghi lịch sử không được làm hỏng câu trả lời
    private void remember(String cid, boolean useMemory, String question, String answer) {
        if (!useMemory) return;
        try {
            chatMemory.add(cid, List.of(new UserMessage(question), new AssistantMessage(answer)));
        } catch (Exception e) {
            log.warn("Không lưu được lịch sử {}: {}", cid, e.getMessage());
        }
    }

    /** body: trả về FE; memoryText: nội dung lưu vào lịch sử (kèm id sản phẩm). */
    private record Reply(ConsultResponse body, String memoryText) {}
}
