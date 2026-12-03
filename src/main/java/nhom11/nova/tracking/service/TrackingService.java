package nhom11.nova.tracking.service;

import nhom11.nova.entity.Product;
import nhom11.nova.tracking.dto.TrackingEventRequest;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public interface TrackingService {

    /** Sản phẩm kèm số người đã xem trong khoảng thời gian (views = 0: sản phẩm bù khi chưa đủ dữ liệu). */
    record Trending(Product product, long views) {}

    /** Lưu sự kiện hợp lệ (tối đa 20 / lần), trả về số sự kiện đã lưu. */
    int record(List<TrackingEventRequest> events, String userId);

    /** Top sản phẩm được xem, dùng cho AI tư vấn. */
    List<Product> topProducts(int days, int limit, BigDecimal maxPrice);

    /** Top sản phẩm được xem kèm số người xem; categoryId != null thì chỉ xét danh mục đó. */
    List<Trending> trending(int days, int limit, BigDecimal maxPrice, UUID categoryId);
}
