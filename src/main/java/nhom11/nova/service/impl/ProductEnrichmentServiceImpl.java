package nhom11.nova.service.impl;

import lombok.extern.slf4j.Slf4j;
import nhom11.nova.entity.Product;
import nhom11.nova.service.ProductEnrichmentService;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import java.util.Objects;
@Slf4j
@Service
public class ProductEnrichmentServiceImpl implements ProductEnrichmentService {

    private static final String TEMPLATE = """
        Bạn là chuyên gia thiết bị máy tính. Chỉ dựa vào thông tin dưới đây, viết một đoạn
        tiếng Việt tối đa 60 từ gồm: tên gọi khác/từ đồng nghĩa, nhóm người dùng phù hợp,
        tình huống sử dụng. TUYỆT ĐỐI không bịa thông số kỹ thuật (RAM, CPU, pin...) và không nêu giá.

        Tên: {name}
        Loại: {category}
        Thương hiệu: {brand}
        Mô tả gốc: {description}
        """;

    private final ChatClient chatClient;

    public ProductEnrichmentServiceImpl(ChatClient.Builder builder) {
        this.chatClient = builder.build();
    }

    @Override
    public String enrich(Product p) {
            return chatClient.prompt()
                    .user(u -> u.text(TEMPLATE)
                            .param("name", p.getName())
                            .param("category", p.getCategory() != null ? p.getCategory().getCategoryName() : "")
                            .param("brand", p.getBrand() != null ? p.getBrand().getBrandName() : "")
                            .param("description", Objects.toString(p.getDescription(), "(không có)")))
                    .call()
                    .content();

    }
}
