package nhom11.nova.ai.service;

import lombok.extern.slf4j.Slf4j;
import nhom11.nova.ai.dto.ConsultAnswer;
import nhom11.nova.ai.dto.ConsultResponse;
import nhom11.nova.ai.dto.SearchIntent;
import nhom11.nova.entity.Product;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.memory.ChatMemory;

@Slf4j
@Service
public class ConsultService {

    private final ChatClient chatClient;
    private final ProductSearchService searchService;
    private final ChatMemory chatMemory;

    public ConsultService(ChatClient.Builder builder, ProductSearchService searchService, ChatMemory chatMemory) {
        this.chatClient = builder.build();
        this.searchService = searchService;
        this.chatMemory = chatMemory;
    }

    public ConsultResponse consult(String conversationId, String message) {
        // 0. Lấy lịch sử hội thoại
        List<Message> history = chatMemory.get(conversationId);
        String historyText = history.stream()
                .map(m -> m.getMessageType() + ": " + m.getText())
                .collect(Collectors.joining("\n"));

        // 1. Tách nhu cầu + ngân sách, có dùng lịch sử để hiểu "cái đó", "loại rẻ hơn"...
        SearchIntent intent = chatClient.prompt()
                .system("""
                Bạn xử lý câu hỏi tìm sản phẩm của cửa hàng thiết bị điện tử. Trả về:
                - searchText: viết lại nhu cầu thành một cụm tiếng Việt chuẩn: sửa lỗi chính tả, thêm dấu,
                  nêu rõ loại sản phẩm và thương hiệu, kèm 1-3 từ đồng nghĩa. KHÔNG đưa ngân sách vào searchText.
                  Ví dụ: "dien thoai ipone" -> "điện thoại iPhone, smartphone"
                - maxPrice: ngân sách tối đa tính bằng VND (20 triệu = 20000000), null nếu không nêu.
                Dựa vào lịch sử hội thoại, viết searchText và maxPrice thành câu ĐỘC LẬP, đủ ý,
                kể cả khi người dùng nói "cái đó", "loại rẻ hơn", "con này có màu khác không".
                """)
                .user("Lịch sử:\n" + (historyText.isBlank() ? "(trống)" : historyText)
                        + "\n\nCâu mới: " + message)
                .call()
                .entity(SearchIntent.class);
        log.info("intent: searchText='{}', maxPrice={}", intent.searchText(), intent.maxPrice());

        // 2. Vector search + lọc bằng DB
        List<Product> products = searchService.search(intent.searchText(), intent.maxPrice());
        if (products.isEmpty()) {
            String answer = "Hiện chưa có sản phẩm phù hợp với yêu cầu của bạn.";
            saveHistory(conversationId, message, answer);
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
                    Dùng lịch sử hội thoại để trả lời liền mạch, tránh lặp lại điều đã nói.
                    Trả về:
                    - answer: câu trả lời ngắn gọn bằng tiếng Việt.
                    - productIds: CHỈ id của những sản phẩm bạn đã nhắc trong answer, copy nguyên văn từ danh sách.
                      Nếu không sản phẩm nào phù hợp thì để mảng rỗng.
                    """)
                    .user("Lịch sử:\n" + (historyText.isBlank() ? "(trống)" : historyText)
                            + "\n\nCâu hỏi: " + message
                            + "\n\nDanh sách sản phẩm:\n" + context)
                    .call()
                    .entity(ConsultAnswer.class);

            // Chỉ giữ id nằm trong danh sách ứng viên (chống model bịa id)
            List<UUID> picked = result.productIds() == null ? List.of() :
                    result.productIds().stream()
                            .map(s -> {
                                try { return UUID.fromString(s.trim()); }
                                catch (Exception e) { return null; }
                            })
                            .filter(allIds::contains)
                            .distinct()
                            .toList();

            // Lưu lịch sử trước khi return
            saveHistory(conversationId, message, result.answer());
            return new ConsultResponse(result.answer(), picked);

        } catch (Exception e) {
            log.warn("Soạn câu trả lời lỗi: {}", e.getMessage());
            String fallback = "Mình tìm được các sản phẩm sau:\n" + context;
            saveHistory(conversationId, message, fallback);
            return new ConsultResponse(fallback, allIds);
        }
    }

    private void saveHistory(String conversationId, String userMessage, String answer) {
        chatMemory.add(conversationId,
                List.of(new UserMessage(userMessage), new AssistantMessage(answer)));
    }
}