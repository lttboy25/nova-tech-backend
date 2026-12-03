package nhom11.nova.tracking.service;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;
import java.util.Map;

/** Số liệu hành vi người dùng cho Manager. "Người" = userId nếu đã đăng nhập, không thì visitorId. */
public interface AdminTrackingService {

    record Period(long views, long visitors, long searches, long zeroSearches) {}

    record Overview(Period current, Period previous) {}

    record ProductStat(String productId, String name, String brand, String category,
                       BigDecimal price, Integer stock, String status, long views, long viewers) {}

    record KeywordStat(String keyword, long searches, long searchers, Double avgResults, long zeroResults) {}

    /** KPI kỳ này (days ngày gần nhất) so với kỳ trước cùng độ dài. */
    Overview overview(int days);

    List<ProductStat> topViewed(int days, int limit);

    /** Sản phẩm được xem nhiều nhưng đang hết hàng. */
    List<ProductStat> hotOutOfStock(int days, int limit);

    /** Số người đã xem của từng sản phẩm trong danh sách ids. */
    Map<String, Long> viewersOf(Collection<String> ids, int days);

    List<KeywordStat> keywords(int days, int limit, boolean zeroOnly);
}
