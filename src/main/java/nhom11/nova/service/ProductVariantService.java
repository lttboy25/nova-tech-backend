package nhom11.nova.service;

import nhom11.nova.dto.variant.VariantRequest;
import nhom11.nova.dto.variant.VariantResponse;
import nhom11.nova.entity.Product;

import java.util.List;
import java.util.UUID;

/** Quản lý biến thể sản phẩm và giữ variantCount / stock / price của Product đồng bộ. */
public interface ProductVariantService {

    /** variants = null: giữ nguyên. Danh sách rỗng: bỏ hết biến thể. */
    void apply(Product product, List<VariantRequest> variants);

    /** Cập nhật variantCount / stock / price của sản phẩm theo các biến thể đang bán. */
    void recalc(Product product);

    List<VariantResponse> list(UUID productId, boolean includeInactive);
}
