package nhom11.nova.tracking.config;

import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Trọng số tính điểm quan tâm của sản phẩm. Đổi trong application.properties, không cần sửa code:
 *   app.tracking.weights.view=1
 *   app.tracking.weights.add-to-cart=3
 *   app.tracking.weights.purchase=5
 * Điểm = số khách đã xem x view + số khách đã thêm giỏ x addToCart + số khách đã mua x purchase
 * (mỗi khách, mỗi loại sự kiện chỉ tính 1 lần cho một sản phẩm).
 */
@Getter
@Component
public class TrackingWeights {

    @Value("${app.tracking.weights.view:1}")
    private int view;

    @Value("${app.tracking.weights.add-to-cart:3}")
    private int addToCart;

    @Value("${app.tracking.weights.purchase:5}")
    private int purchase;
}
