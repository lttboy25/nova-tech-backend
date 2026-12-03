package nhom11.nova.dto.ai;

import java.util.UUID;

/** Một món AI đã thêm vào giỏ. variantId / variantName = null nếu sản phẩm không có phiên bản. */
public record CartAddedItem(UUID productId, String name, UUID variantId, String variantName, int quantity) {}
