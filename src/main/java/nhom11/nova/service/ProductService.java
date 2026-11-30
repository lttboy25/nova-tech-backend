package nhom11.nova.service;

import nhom11.nova.dto.product.*;
import nhom11.nova.enums.ProductStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

/**
 * nova
 * Author: Phi Hoàng
 * Date: 08/09/2026
 */
public interface ProductService {
    ProductResponse createProduct(ProductRequest request);

    List<ProductResponse> getProductsByBrand(UUID brandId);

    ProductResponse updateProduct(UUID productId, ProductUpdateRequest request);

    void deleteProduct(UUID productId);
    void restoreProduct(UUID productId);
    void adjustStock(UUID productId, StockAdjustmentRequest request);
    ProductDetailResponse getProductDetail(UUID productId);

    /** Sản phẩm bán chạy nhất trong {@code days} ngày (đơn chưa hủy), lọc theo danh mục nếu có. */
    List<BestSellingProductResponse> getBestSellers(int days, int limit, UUID categoryId);
    // ProductService.java
    Page<ProductSummaryResponse> getProducts(
            String keyword, UUID categoryId, UUID brandId,
            BigDecimal minPrice, BigDecimal maxPrice, ProductStatus status, Boolean outOfStock,
            int page, int size, String sortBy, String sortDir, boolean includeDeleted);}
