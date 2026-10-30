package nhom11.nova.ai.tool;

import lombok.RequiredArgsConstructor;
import nhom11.nova.ai.document.OrderDraft;
import nhom11.nova.ai.service.OrderAutomationService;
import nhom11.nova.ai.service.ProductSearchService;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

@Component
@RequiredArgsConstructor
public class CustomerOrderTools {
    private final ProductSearchService searchService;
    private final OrderAutomationService automation;

    public record ProductBrief(String productId, String name, BigDecimal price, int stock,
                               String brand, String category) {}

    @Tool(description = """
        Tìm sản phẩm theo ý nghĩa (hiểu đồng nghĩa, đa ngôn ngữ, ví dụ 'laptop' = 'máy tính xách tay').
        Trả tối đa 5 sản phẩm còn bán. Luôn dùng tool này để lấy productId, không tự bịa.""")
    public List<ProductBrief> searchProducts(
            @ToolParam(description = "Từ khoá hoặc mô tả sản phẩm khách muốn") String query) {
        return searchService.search(query, 5).stream()
                .map(p -> new ProductBrief(p.getProductId().toString(), p.getName(), p.getPrice(),
                        p.getStock() == null ? 0 : p.getStock(),
                        p.getBrand().getBrandName(), p.getCategory().getCategoryName()))
                .toList();
    }

    @Tool(description = """
        Tạo ĐƠN NHÁP cho khách xác nhận, KHÔNG đặt hàng thật. Chỉ gọi khi đã chắc đúng 1 sản phẩm
        (productId từ searchProducts) và khách đã nói số lượng. Nếu có nhiều sản phẩm phù hợp, hãy hỏi khách chọn.""")
    @SuppressWarnings("unchecked")
    public Map<String, Object> prepareOrder(
            @ToolParam(description = "productId lấy từ searchProducts") String productId,
            @ToolParam(description = "Số lượng, số nguyên dương") int quantity,
            @ToolParam(description = "CASH hoặc CREDIT_CARD; bỏ trống nếu khách không nói", required = false) String paymentMethod,
            ToolContext ctx) {
        String email = (String) ctx.getContext().get("email");               // từ JWT, AI không điều khiển được
        var holder = (AtomicReference<OrderDraft>) ctx.getContext().get("draftHolder");
        return automation.prepareDraft(email, productId, quantity, paymentMethod, holder);
    }
}
