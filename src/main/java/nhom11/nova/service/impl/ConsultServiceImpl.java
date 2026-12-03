package nhom11.nova.service.impl;

import lombok.extern.slf4j.Slf4j;
import nhom11.nova.dto.ai.ConsultAnswer;
import nhom11.nova.dto.ai.ConsultRequest;
import nhom11.nova.dto.ai.ConsultResponse;
import nhom11.nova.dto.ai.SearchIntent;
import nhom11.nova.entity.Product;
import nhom11.nova.service.ConsultService;
import nhom11.nova.service.ProductSearchService;
import nhom11.nova.tracking.service.TrackingService;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
public class ConsultServiceImpl implements ConsultService {

    private final ChatClient chatClient;
    private final ProductSearchService searchService;
    private final ChatMemory chatMemory;
    private final TrackingService trackingService;

public ConsultServiceImpl(ChatClient.Builder builder, ProductSearchService searchService, ChatMemory chatMemory, TrackingService trackingService) {
        this.chatClient = builder.build();
        this.searchService = searchService;
        this.chatMemory = chatMemory;
        this.trackingService = trackingService;
    }

    @Override
    public ConsultResponse consult(ConsultRequest req) {
        String message = req.message();
        String cid = req.conversationId();
        boolean useMemory = cid != null && !cid.isBlank();

        // 0. Đọc lịch sử hội thoại (rỗng nếu FE không gửi conversationId)
        String historyText = useMemory
                ? chatMemory.get(cid).stream()
                .map(m -> m.getMessageType() + ": " + m.getText())
                .collect(Collectors.joining("\n"))
                : "";
        String historyBlock = historyText.isBlank() ? "" : "Lịch sử hội thoại:\n" + historyText + "\n\n";

        // 1. Hiểu câu hỏi (có xét lịch sử)
        SearchIntent intent = chatClient.prompt()
                .system("""
                Bạn xử lý câu hỏi tìm sản phẩm của cửa hàng thiết bị điện tử. Trả về:
                - searchText: viết lại nhu cầu thành một cụm tiếng Việt chuẩn: sửa lỗi chính tả, thêm dấu,
                  nêu rõ loại sản phẩm và thương hiệu, kèm 1-3 từ đồng nghĩa. KHÔNG đưa ngân sách vào searchText.
                  Ví dụ: "dien thoai iphone" -> "điện thoại iPhone, smartphone"
                - maxPrice: ngân sách tối đa tính bằng VND (20 triệu = 20000000), null nếu không nêu.
                Nếu có lịch sử hội thoại, hãy hiểu câu mới trong ngữ cảnh đó và viết searchText, maxPrice
                thành câu ĐỘC LẬP, đủ ý, kể cả khi người dùng nói "loại rẻ hơn", "cái đó", "máy thứ hai"
                (ví dụ "rẻ hơn" nghĩa là maxPrice thấp hơn giá sản phẩm vừa được giới thiệu).
                Nếu câu mới đổi chủ đề thì bỏ qua lịch sử.
                - intentType: "TRENDING" nếu người dùng hỏi sản phẩm hot, bán chạy, được quan tâm/xem nhiều nhất hiện nay;
                                ngược lại là "SEARCH".
                """)
                .user(historyBlock + "Câu hỏi mới: " + message)
                .call()
                .entity(SearchIntent.class);
        log.info("intent: searchText='{}', maxPrice={}", intent.searchText(), intent.maxPrice());

        // 2. Vector search + lọc bằng DB
        boolean trending = "TRENDING".equalsIgnoreCase(intent.intentType());
        List<Product> products = trending
                ? trackingService.topProducts(7, 5, intent.maxPrice())
                : searchService.search(intent.searchText(), intent.maxPrice());
        if (products.isEmpty()) {
            String answer = trending
                    ? "Hiện chưa có đủ dữ liệu về sản phẩm được quan tâm."
                    : "Hiện chưa có sản phẩm phù hợp với yêu cầu của bạn.";
            remember(cid, useMemory, message, answer);
            return new ConsultResponse(answer, List.of());
        }

        // 3. Soạn câu trả lời từ dữ liệu THẬT trong DB
        String context = products.stream()
                .map(p -> "- id=" + p.getProductId() + " | " + p.getName()
                        + " | giá: " + p.getPrice() + " VND | còn " + p.getStock())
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
                            + (trending ? "\n(Danh sách xếp theo mức độ quan tâm của khách hàng 7 ngày qua, sản phẩm đầu là được quan tâm nhất.)" : "")
                            + "\n\nDanh sách sản phẩm:\n" + context)
                    .call()
                    .entity(ConsultAnswer.class);

            List<UUID> picked = result.productIds() == null ? List.of() :
                    result.productIds().stream()
                            .map(s -> {
                                try { return UUID.fromString(s.trim()); }
                                catch (Exception e) { return null; }
                            })
                            .filter(allIds::contains)
                            .distinct()
                            .toList();

            String shown = products.stream()
                    .filter(p -> picked.contains(p.getProductId()))
                    .map(p -> p.getName() + " (" + p.getPrice().toPlainString() + " VND)")
                    .collect(Collectors.joining("; "));
            String memoryText = shown.isBlank()
                    ? result.answer()
                    : result.answer() + "\n[Sản phẩm đã giới thiệu: " + shown + "]";
            remember(cid, useMemory, message, memoryText);
            return new ConsultResponse(result.answer(), picked);

        } catch (Exception e) {
            log.warn("Soạn câu trả lời lỗi: {}", e.getMessage());
            String answer = "Mình tìm được các sản phẩm sau:\n" + context;
            remember(cid, useMemory, message, answer);
            return new ConsultResponse(answer, allIds);
        }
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
}