package nhom11.nova.dto.ai;

import java.math.BigDecimal;
import java.util.List;

/**
 * Ý định của câu hỏi do AI phân tích.
 * intentType: SEARCH | TRENDING | RANK_VIEWS | ADD_TO_CART
 * refProductIds: id các sản phẩm (đã giới thiệu trong hội thoại) mà người dùng đang nhắc tới
 * quantity, variantHint: chỉ dùng cho ADD_TO_CART
 */
public record SearchIntent(String intentType, String searchText, BigDecimal maxPrice,
                           List<String> refProductIds, Integer quantity, String variantHint) {}
