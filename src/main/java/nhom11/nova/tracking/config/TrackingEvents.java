package nhom11.nova.tracking.config;

import java.util.List;
import java.util.Set;

/** Các loại sự kiện user tracking. */
public final class TrackingEvents {

    public static final String VIEW_PRODUCT = "VIEW_PRODUCT";
    public static final String SEARCH = "SEARCH";
    public static final String ADD_TO_CART = "ADD_TO_CART";
    /** Chỉ backend ghi (khi tạo đơn thành công), FE không gửi được. */
    public static final String PURCHASE = "PURCHASE";

    /** Sự kiện FE được phép gửi qua POST /tracking/events. */
    public static final Set<String> FROM_CLIENT = Set.of(VIEW_PRODUCT, SEARCH, ADD_TO_CART);

    /** Sự kiện gắn với sản phẩm, dùng để tính điểm quan tâm. */
    public static final List<String> INTEREST = List.of(VIEW_PRODUCT, ADD_TO_CART, PURCHASE);

    private TrackingEvents() {
    }
}
