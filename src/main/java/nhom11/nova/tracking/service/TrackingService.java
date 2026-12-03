package nhom11.nova.tracking.service;

import nhom11.nova.entity.Product;
import nhom11.nova.tracking.dto.TrackingEventRequest;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

public interface TrackingService {

    /**
     * Mức độ quan tâm của 1 sản phẩm trong khoảng thời gian.
     * viewers / cartAdders / buyers: số khách khác nhau đã xem / thêm giỏ / mua.
     * views: tổng lượt xem (kể cả xem lại). viewedThenCarted: số khách vừa xem vừa thêm giỏ.
     * people: số khách có ít nhất 1 tương tác. score: điểm quan tâm có trọng số.
     */
    record Interest(String productId, long views, long viewers, long cartAdders, long buyers,
                    long viewedThenCarted, long people, long score) {

        public static Interest empty(String productId) {
            return new Interest(productId, 0, 0, 0, 0, 0, 0, 0);
        }

        /** % khách đã xem rồi thêm giỏ; null nếu chưa ai xem. */
        public Double cartRate() {
            return viewers == 0 ? null : Math.round(viewedThenCarted * 1000.0 / viewers) / 10.0;
        }
    }

    /** Sản phẩm kèm mức độ quan tâm (stats.score = 0: sản phẩm bù khi chưa đủ dữ liệu). */
    record Trending(Product product, Interest stats) {}

    /** Lưu sự kiện hợp lệ do FE gửi (tối đa 20 / lần), trả về số sự kiện đã lưu. */
    int record(List<TrackingEventRequest> events, String userId);

    /**
     * Sự kiện do backend ghi (PURCHASE khi tạo đơn, ADD_TO_CART khi AI thêm giỏ).
     * Đang trong giao dịch DB thì chỉ ghi sau khi commit; lỗi ghi chỉ log, không làm hỏng nghiệp vụ.
     */
    void recordServerEvent(String type, String userId, Collection<UUID> productIds, String source);

    /**
     * Điểm quan tâm của các sản phẩm trong `days` ngày, xếp giảm dần theo điểm.
     * productIds = null: mọi sản phẩm; limit <= 0: không giới hạn.
     */
    List<Interest> interest(int days, Collection<String> productIds, int limit);

    /** Sản phẩm được quan tâm nhất (đang bán, còn hàng); categoryId != null thì chỉ xét danh mục đó. */
    List<Trending> trending(int days, int limit, BigDecimal maxPrice, UUID categoryId);
}
