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

    private final ChatClient chatClient;
    private final ProductSearchService searchService;

    public ConsultService(ChatClient.Builder builder, ProductSearchService searchService) {
        this.chatClient = builder.build();
        this.searchService = searchService;
    }

    public ConsultResponse consult(String message) {
        // 1. Tách nhu cầu + ngân sách (VND, số nguyên; null nếu user không nói)
        SearchIntent intent = chatClient.prompt()
                .system("Bạn xử lý câu hỏi tìm sản phẩm của cửa hàng thiết bị điện tử. Trả về:\n" +
                        "    - searchText: viết lại nhu cầu thành một cụm tiếng Việt chuẩn: sửa lỗi chính tả, thêm dấu,\n" +
                        "      nêu rõ loại sản phẩm và thương hiệu, kèm 1-3 từ đồng nghĩa. KHÔNG đưa ngân sách vào searchText.\n" +
                        "      Ví dụ: \"dien thoai ipone\" -> \"điện thoại iPhone, smartphone\"\n" +
                        "    - maxPrice: ngân sách tối đa tính bằng VND (20 triệu = 20000000), null nếu không nêu.")
                .user(message)
                .call()
                .entity(SearchIntent.class);
        log.info("intent: searchText='{}', maxPrice={}", intent.searchText(), intent.maxPrice());
        // 2. Vector search + lọc bằng DB
        List<Product> products = searchService.search(intent.searchText(), intent.maxPrice());
        if (products.isEmpty()) {
            return new ConsultResponse("Hiện chưa có sản phẩm phù hợp với yêu cầu của bạn.", List.of());
        }

        // 3. Soạn câu trả lời từ dữ liệu THẬT trong DB
        String context = products.stream()
                .map(p -> "- " + p.getName() + " | giá: " + p.getPrice() + " VND | còn " + p.getStock())
                .collect(Collectors.joining("\n"));

        String answer = chatClient.prompt()
                .system("Bạn là tư vấn viên NOVATECH. Chỉ giới thiệu các sản phẩm trong danh sách được cung cấp, " +
                        "không bịa sản phẩm hay thông số. Trả lời ngắn gọn bằng tiếng Việt.")
                .user("Câu hỏi: " + message + "\n\nDanh sách sản phẩm:\n" + context)
                .call()
                .content();

        return new ConsultResponse(answer, products.stream().map(Product::getProductId).toList());
    }
}