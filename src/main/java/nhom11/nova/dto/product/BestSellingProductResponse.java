package nhom11.nova.dto.product;

import com.fasterxml.jackson.annotation.JsonUnwrapped;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Sản phẩm bán chạy: giữ nguyên các trường của ProductSummaryResponse (JSON phẳng, FE đọc như danh sách
 * sản phẩm bình thường) + soldQuantity = tổng số lượng đã bán trong khoảng thời gian.
 */
@Getter
@AllArgsConstructor
public class BestSellingProductResponse {
    @JsonUnwrapped
    private ProductSummaryResponse product;
    private long soldQuantity;
}
