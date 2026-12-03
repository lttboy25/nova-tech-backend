package nhom11.nova.service.impl;

import lombok.RequiredArgsConstructor;
import nhom11.nova.dto.variant.VariantRequest;
import nhom11.nova.dto.variant.VariantResponse;
import nhom11.nova.entity.Product;
import nhom11.nova.entity.ProductVariant;
import nhom11.nova.exception.AppException;
import nhom11.nova.exception.ErrorCode;
import nhom11.nova.repository.ProductVariantRepository;
import nhom11.nova.service.ProductVariantService;
import nhom11.nova.util.ProductSpecUtil;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Lưu danh sách biến thể từ form sản phẩm của Manager và giữ Product đồng bộ:
 *  - variantCount = số biến thể đang bán
 *  - stock        = tổng tồn kho các biến thể đang bán
 *  - price        = giá thấp nhất trong các biến thể đang bán
 * Biến thể bị bỏ khỏi form: đã có trong đơn hàng -> chỉ ngừng bán (giữ lịch sử), chưa có -> xóa hẳn.
 * Biến thể ngừng bán / bị xóa cũng được gỡ khỏi giỏ hàng của khách.
 */
@Service
@RequiredArgsConstructor
public class ProductVariantServiceImpl implements ProductVariantService {

    private static final int MAX_VARIANTS = 50;

    private final ProductVariantRepository variantRepository;

    /** variants = null: giữ nguyên. Danh sách rỗng: bỏ hết biến thể (sản phẩm bán như thường). */
    @Override
    public void apply(Product product, List<VariantRequest> variants) {
        if (variants == null) return;
        if (variants.size() > MAX_VARIANTS) {
            throw new AppException(ErrorCode.VARIANT_INVALID, "Tối đa " + MAX_VARIANTS + " biến thể cho một sản phẩm");
        }

        List<ProductVariant> existing = product.getProductId() == null
                ? new ArrayList<>()
                : variantRepository.findByProduct_ProductIdOrderBySortOrderAscCreatedAtAsc(product.getProductId());
        Map<UUID, ProductVariant> byId = existing.stream()
                .collect(Collectors.toMap(ProductVariant::getVariantId, v -> v));

        Set<String> names = new HashSet<>();
        Set<UUID> kept = new HashSet<>();
        int order = 0;
        for (VariantRequest req : variants) {
            Map<String, String> options = cleanOptions(req.options());
            String name = req.name() == null || req.name().isBlank()
                    ? String.join(" / ", options.values())
                    : req.name().trim();
            if (name.isBlank()) {
                throw new AppException(ErrorCode.VARIANT_INVALID, "Mỗi biến thể cần có tên hoặc thuộc tính (vd Màu sắc: Đen)");
            }
            if (!names.add(name.toLowerCase(Locale.ROOT))) {
                throw new AppException(ErrorCode.VARIANT_INVALID, "Biến thể \"" + name + "\" bị trùng");
            }
            if (req.price() == null || req.price().compareTo(BigDecimal.ZERO) <= 0) {
                throw new AppException(ErrorCode.VARIANT_INVALID, "Giá của biến thể \"" + name + "\" phải lớn hơn 0");
            }
            if (req.stock() == null || req.stock() < 0) {
                throw new AppException(ErrorCode.VARIANT_INVALID, "Tồn kho của biến thể \"" + name + "\" phải >= 0");
            }

            ProductVariant v;
            if (req.variantId() != null) {
                v = byId.get(req.variantId());
                if (v == null) throw new AppException(ErrorCode.VARIANT_NOT_FOUND);
            } else {
                v = ProductVariant.builder().product(product).build();
            }
            v.setName(name);
            v.setOptions(options.isEmpty() ? null : ProductSpecUtil.toJson(options));
            v.setSku(req.sku() == null || req.sku().isBlank() ? null : req.sku().trim());
            v.setPrice(req.price());
            v.setStock(req.stock());
            v.setImageUrl(req.imageUrl() == null || req.imageUrl().isBlank() ? null : req.imageUrl().trim());
            v.setActive(req.active() == null || req.active());
            v.setSortOrder(order++);
            v = variantRepository.save(v);
            kept.add(v.getVariantId());
            if (!v.getActive()) variantRepository.removeFromCarts(v.getVariantId());
        }

        // Biến thể không còn trong form
        for (ProductVariant old : existing) {
            if (kept.contains(old.getVariantId())) continue;
            variantRepository.removeFromCarts(old.getVariantId());
            if (variantRepository.isUsedInOrders(old.getVariantId())) {
                old.setActive(false);
                variantRepository.save(old);
            } else {
                variantRepository.delete(old);
            }
        }
        recalc(product);
    }

    /** Cập nhật variantCount / stock / price của sản phẩm theo các biến thể đang bán. */
    @Override
    public void recalc(Product product) {
        if (product.getProductId() == null) return;
        List<ProductVariant> active = variantRepository
                .findByProduct_ProductIdOrderBySortOrderAscCreatedAtAsc(product.getProductId()).stream()
                .filter(v -> Boolean.TRUE.equals(v.getActive()))
                .toList();
        product.setVariantCount(active.size());
        if (active.isEmpty()) return; // không có biến thể: giữ giá / tồn kho nhập tay của sản phẩm
        product.setStock(active.stream().mapToInt(ProductVariant::getStock).sum());
        product.setPrice(active.stream().map(ProductVariant::getPrice).min(BigDecimal::compareTo).orElse(product.getPrice()));
    }

    @Override
    public List<VariantResponse> list(UUID productId, boolean includeInactive) {
        return variantRepository.findByProduct_ProductIdOrderBySortOrderAscCreatedAtAsc(productId).stream()
                .filter(v -> includeInactive || Boolean.TRUE.equals(v.getActive()))
                .map(ProductVariantServiceImpl::toResponse)
                .toList();
    }

    private static VariantResponse toResponse(ProductVariant v) {
        return VariantResponse.builder()
                .variantId(v.getVariantId())
                .name(v.getName())
                .options(ProductSpecUtil.fromJson(v.getOptions()))
                .sku(v.getSku())
                .price(v.getPrice())
                .stock(v.getStock())
                .outOfStock(v.getStock() == null || v.getStock() <= 0)
                .imageUrl(v.getImageUrl())
                .active(Boolean.TRUE.equals(v.getActive()))
                .build();
    }

    private static Map<String, String> cleanOptions(Map<String, String> raw) {
        Map<String, String> out = new LinkedHashMap<>();
        if (raw == null) return out;
        raw.forEach((k, v) -> {
            if (k != null && !k.isBlank() && v != null && !v.isBlank()) out.put(k.trim(), v.trim());
        });
        return out;
    }
}
