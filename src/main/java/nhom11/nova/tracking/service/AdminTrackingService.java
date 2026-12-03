package nhom11.nova.tracking.service;

import nhom11.nova.tracking.service.TrackingService.Interest;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;
import java.util.Map;

/** Số liệu hành vi người dùng cho Manager. "Khách" = userId nếu đã đăng nhập, không thì visitorId. */
public interface AdminTrackingService {

    /**
     * KPI của một kỳ. cartAdds / purchases: số lượt thêm giỏ / số sản phẩm được mua.
     * cartRate: % (khách, sản phẩm) đã xem rồi thêm giỏ trên tổng (khách, sản phẩm) đã xem; null nếu chưa có lượt xem.
     */
    record Period(long views, long visitors, long searches, long zeroSearches,
                  long cartAdds, long purchases, Double cartRate) {}

    record Overview(Period current, Period previous) {}

    /** Thông tin sản phẩm + mức độ quan tâm (xem TrackingService.Interest). cartRate tính theo %. */
    record ProductStat(String productId, String name, String brand, String category,
                       BigDecimal price, Integer stock, String status,
                       long views, long viewers, long cartAdders, long buyers, long people,
                       long score, Double cartRate) {}

    record KeywordStat(String keyword, long searches, long searchers, Double avgResults, long zeroResults) {}

    /** KPI kỳ này (days ngày gần nhất) so với kỳ trước cùng độ dài. */
    Overview overview(int days);

    /** Top sản phẩm theo điểm quan tâm. */
    List<ProductStat> topInterest(int days, int limit);

    /** Sản phẩm được quan tâm nhiều (theo điểm) nhưng đang hết hàng. */
    List<ProductStat> hotOutOfStock(int days, int limit);

    /** Sản phẩm có từ minViewers khách xem trở lên nhưng tỉ lệ thêm giỏ thấp nhất. */
    List<ProductStat> lowCartRate(int days, int limit, int minViewers);

    /** Mức độ quan tâm của từng sản phẩm trong danh sách ids (sản phẩm chưa có tương tác: điểm 0). */
    Map<String, Interest> interestOf(Collection<String> ids, int days);

    List<KeywordStat> keywords(int days, int limit, boolean zeroOnly);
}
