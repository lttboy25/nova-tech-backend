package nhom11.nova.ai.service;

import lombok.extern.slf4j.Slf4j;
import nhom11.nova.ai.dto.ConsultResponse;
import nhom11.nova.ai.dto.SearchIntent;
import nhom11.nova.entity.Product;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class ConsultService {

    // ChatClient.Builder được build từ ChatModel @Primary (Gemini -> Ollama fallback, xem AiConfig)
    private final ChatClient chatClient;
    private final ProductSearchService searchService;

    public ConsultService(ChatClient.Builder builder, ProductSearchService searchService) {
        this.chatClient = builder.build();
        this.searchService = searchService;
    }

    public ConsultResponse consult(String message) {
        // 1. Tách nhu cầu + ngân sách (VND, số nguyên; null nếu user không nói)
        log.info("[CONSULT] Câu hỏi: \"{}\"", message);
        SearchIntent intent;
        try {
            intent = chatClient.prompt()
                    .system("Trích từ câu hỏi: searchText (nhu cầu, viết rõ loại sản phẩm) và " +
                            "maxPrice (ngân sách tối đa tính bằng VND, null nếu không có).")
                    .user(message)
                    .call()
                    .entity(SearchIntent.class);
            log.info("[CONSULT] Intent: searchText=\"{}\", maxPrice={}",
                    intent.searchText(), intent.maxPrice());
        } catch (Exception e) {
            // cả Gemini lẫn Ollama đều lỗi
            log.warn("Trích intent lỗi: {}", e.getMessage());
            intent = new SearchIntent(message, null);
        }

        // 2. Vector search + lọc bằng DB
        List<Product> products = searchService.search(intent.searchText(), intent.maxPrice());
        log.info("[CONSULT] Tìm được {} sản phẩm: {}", products.size(),
                products.stream().map(Product::getName).toList());
        if (products.isEmpty()) {
            return new ConsultResponse("Hiện chưa có sản phẩm phù hợp với yêu cầu của bạn.", List.of());
        }

        // 3. Soạn câu trả lời từ dữ liệu THẬT trong DB
        String context = products.stream()
                .map(p -> "- " + p.getName() + " | giá: " + p.getPrice() + " VND | còn " + p.getStock())
                .collect(Collectors.joining("\n"));

        String answer;
        try {
            answer = chatClient.prompt()
                    .system("Bạn là tư vấn viên NOVATECH. Chỉ giới thiệu các sản phẩm trong danh sách được cung cấp, " +
                            "không bịa sản phẩm hay thông số. Trả lời ngắn gọn bằng tiếng Việt.")
                    .user("Câu hỏi: " + message + "\n\nDanh sách sản phẩm:\n" + context)
                    .call()
                    .content();
        } catch (Exception e) {
            log.warn("Soạn câu trả lời lỗi: {}", e.getMessage());
            answer = "Mình tìm được các sản phẩm phù hợp với bạn:\n" + context;
        }

        return new ConsultResponse(answer, products.stream().map(Product::getProductId).toList());
    }
}
