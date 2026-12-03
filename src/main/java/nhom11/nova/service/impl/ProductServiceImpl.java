package nhom11.nova.service.impl;

import lombok.RequiredArgsConstructor;
import nhom11.nova.dto.ai.ProductChangedEvent;
import nhom11.nova.dto.product.*;
import nhom11.nova.entity.Brand;
import nhom11.nova.entity.Category;
import nhom11.nova.entity.Product;
import nhom11.nova.entity.ProductImage;
import nhom11.nova.enums.BrandStatus;
import nhom11.nova.enums.CategoryStatus;
import nhom11.nova.enums.ProductStatus;
import nhom11.nova.enums.StockAjustmentType;
import nhom11.nova.exception.AppException;
import nhom11.nova.exception.ErrorCode;
import nhom11.nova.repository.BrandRepository;
import nhom11.nova.repository.CategoryRepository;
import nhom11.nova.repository.OrderDetailRepository;
import nhom11.nova.repository.ProductRepository;
import nhom11.nova.repository.ReviewRepository;
import nhom11.nova.service.ProductService;
import nhom11.nova.service.ProductVariantService;
import nhom11.nova.util.ProductSpecUtil;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of("price", "name", "createdAt");
    private static final int MAX_PAGE_SIZE = 100;

    private final ProductRepository productRepository;
    private final BrandRepository brandRepository;
    private final CategoryRepository categoryRepository;
    private final ApplicationEventPublisher events;
    private final OrderDetailRepository orderDetailRepository;
    private final ReviewRepository reviewRepository;
    private final ProductVariantService variantService;

    @Override
    @Transactional
    public ProductResponse createProduct(ProductRequest request) {
        Brand brand = brandRepository.findById(request.brandId())
                .orElseThrow(() -> new AppException(ErrorCode.BRAND_NOT_FOUND));
        Category category = categoryRepository.findById(request.categoryId())
                .orElseThrow(() -> new AppException(ErrorCode.CATEGORY_NOT_FOUND));

        if (brand.getBrandStatus() != BrandStatus.ACTIVE) {
            throw new AppException(ErrorCode.BRAND_INACTIVE);
        }
        if (category.getStatus() != CategoryStatus.ACTIVE) {
            throw new AppException(ErrorCode.CATEGORY_INACTIVE);
        }

        String name = request.name().trim();
        if (productRepository.existsByNameIgnoreCaseAndBrand_BrandId(name, brand.getBrandId())) {
            throw new AppException(ErrorCode.PRODUCT_ALREADY_EXISTS);
        }

        Product product = Product.builder()
                .name(name)
                .description(request.description())
                .specifications(ProductSpecUtil.toJson(request.specifications()))
                .price(request.price())
                .stock(request.stock())
                .status(ProductStatus.ACTIVE)
                .brand(brand)
                .category(category)
                .build();

        Product saved = productRepository.save(product);
        if (request.variants() != null && !request.variants().isEmpty()) {
            variantService.apply(saved, request.variants());   // tính lại giá / tồn kho theo biến thể
            syncStockStatus(saved);
            saved = productRepository.save(saved);
        }
        events.publishEvent(new ProductChangedEvent(saved.getProductId()));
        return toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductResponse> getProductsByBrand(UUID brandId) {
        if (!brandRepository.existsById(brandId)) {
            throw new AppException(ErrorCode.BRAND_NOT_FOUND);
        }

        return productRepository
                .findByBrand_BrandId(brandId, Sort.by(Sort.Direction.ASC, "name"))
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public ProductResponse updateProduct(UUID productId, ProductUpdateRequest request) {
        Product product = findProduct(productId);

        String name = request.name().trim();
        UUID brandId = product.getBrand().getBrandId();

        if (productRepository.existsByNameIgnoreCaseAndBrand_BrandIdAndProductIdNot(name, brandId, productId)) {
            throw new AppException(ErrorCode.PRODUCT_ALREADY_EXISTS);
        }

        product.setName(name);
        product.setDescription(request.description());
        if (request.specifications() != null) {
            product.setSpecifications(ProductSpecUtil.toJson(request.specifications()));
        }
        product.setPrice(request.price());
        product.setStock(request.stock());
        variantService.apply(product, request.variants());
        variantService.recalc(product);   // có biến thể: giá / tồn kho lấy từ biến thể, bỏ qua số nhập tay
        syncStockStatus(product);

        Product saved = productRepository.save(product);
        events.publishEvent(new ProductChangedEvent(saved.getProductId()));
        return toResponse(saved);
    }

    @Override
    @Transactional
    public void deleteProduct(UUID productId) {
        Product product = findProduct(productId);

        if (product.getStatus() == ProductStatus.INACTIVE) {
            throw new AppException(ErrorCode.PRODUCT_DELETED, "Sản phẩm đã bị xóa trước đó");
        }

        product.deactivate();
        productRepository.save(product);
        events.publishEvent(new ProductChangedEvent(productId));
    }

    @Override
    @Transactional
    public void restoreProduct(UUID productId) {
        Product product = findProduct(productId);

        if (product.getStatus() != ProductStatus.INACTIVE) {
            throw new AppException(ErrorCode.PRODUCT_NOT_DELETED,
                    "Sản phẩm chưa bị xóa, không cần khôi phục");
        }

        product.activate();
        syncStockStatus(product);
        productRepository.save(product);
        events.publishEvent(new ProductChangedEvent(productId));
    }

    @Override
    @Transactional
    public void adjustStock(UUID productId, StockAdjustmentRequest request) {
        Product product = findProduct(productId);

        if (product.getStatus() == ProductStatus.INACTIVE) {
            throw new AppException(ErrorCode.PRODUCT_DELETED);
        }
        if (product.hasVariants()) {
            throw new AppException(ErrorCode.VARIANT_STOCK_MANAGED);
        }

        int delta = request.getType() == StockAjustmentType.SALE
                ? -request.getQuantity()
                : request.getQuantity();

        // Kiểm tra trực tiếp thay vì bắt IllegalArgumentException (dễ nuốt nhầm lỗi khác)
        if (product.getStock() + delta < 0) {
            throw new AppException(ErrorCode.INSUFFICIENT_STOCK,
                    "Không đủ tồn kho: hiện có " + product.getStock()
                            + ", yêu cầu " + request.getQuantity());
        }

        product.updateStockProduct(delta);
        syncStockStatus(product);

        events.publishEvent(new ProductChangedEvent(product.getProductId()));
        productRepository.save(product);
    }

    @Override
    @Transactional(readOnly = true)
    public ProductDetailResponse getProductDetail(UUID productId) {
        // 1. Lấy sản phẩm trước
        Product product = productRepository.findWithDetailsByProductId(productId)
                .orElseThrow(() -> new AppException(ErrorCode.PRODUCT_NOT_FOUND));

        // 2. Sản phẩm đã xóa (INACTIVE) chỉ MANAGER mới xem được, người khác coi như không tồn tại
        if (product.getStatus() == ProductStatus.INACTIVE && !isCurrentUserManager()) {
            throw new AppException(ErrorCode.PRODUCT_NOT_FOUND);
        }

        // Điểm đánh giá: [AVG, COUNT]; chưa có đánh giá -> averageRating = null
        Object[] stats = reviewRepository.ratingStats(productId).stream().findFirst().orElse(new Object[]{null, 0L});
        Double average = stats[0] == null ? null : Math.round(((Number) stats[0]).doubleValue() * 10) / 10.0;
        long reviewCount = stats[1] == null ? 0 : ((Number) stats[1]).longValue();

        return ProductDetailResponse.builder()
                .productId(product.getProductId())
                .name(product.getName())
                .description(product.getDescription())
                .price(product.getPrice())
                .stock(product.getStock())
                .outOfStockNow(product.getStock() == 0)
                .status(product.getStatus())
                .brand(BrandSummaryResponse.builder()
                        .brandId(product.getBrand().getBrandId())
                        .name(product.getBrand().getBrandName())
                        .build())
                .category(CategorySummaryResponse.builder()
                        .categoryId(product.getCategory().getCategoryId())
                        .name(product.getCategory().getCategoryName())
                        .build())
                .images(product.getImages().stream()
                        .map(img -> ProductImageResponse.builder()
                                .imageId(img.getImageId())
                                .imageUrl(img.getImageUrl())
                                .isPrimary(img.getIsPrimary())
                                .publicId(img.getPublicId())
                                .build())
                        .toList())
                .specifications(ProductSpecUtil.fromJson(product.getSpecifications()))
                .averageRating(average)
                .reviewCount(reviewCount)
                .variants(variantService.list(product.getProductId(), isCurrentUserManager()))
                .createdAt(product.getCreatedAt())
                .build();
    }

    private boolean isCurrentUserManager() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth != null
                && auth.isAuthenticated()
                && auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_MANAGER"));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProductSummaryResponse> getProducts(
            String keyword, UUID categoryId, UUID brandId,
            BigDecimal minPrice, BigDecimal maxPrice, ProductStatus status, Boolean outOfStock,
            int page, int size, String sortBy, String sortDir, boolean includeDeleted) {

        if (minPrice != null && maxPrice != null && minPrice.compareTo(maxPrice) > 0) {
            throw new AppException(ErrorCode.INVALID_PRICE_RANGE,
                    "minPrice (" + minPrice + ") không được lớn hơn maxPrice (" + maxPrice + ")");
        }
        if (!ALLOWED_SORT_FIELDS.contains(sortBy)) {
            throw new AppException(ErrorCode.INVALID_SORT_FIELD,
                    "sortBy không hợp lệ, chỉ nhận: " + ALLOWED_SORT_FIELDS);
        }
        if (page < 0 || size < 1) {
            throw new AppException(ErrorCode.INVALID_PAGE_SIZE,
                    "page phải >= 0 và size phải >= 1");
        }
        size = Math.min(size, MAX_PAGE_SIZE);

        Sort.Direction direction = "asc".equalsIgnoreCase(sortDir) ? Sort.Direction.ASC : Sort.Direction.DESC;
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortBy));

        String safeKeyword = (keyword == null || keyword.isBlank()) ? null : keyword.trim();
        boolean effectiveIncludeDeleted = isCurrentUserManager() && (includeDeleted || status == ProductStatus.INACTIVE);

        Page<Product> products = productRepository.searchProducts(
                safeKeyword, categoryId, brandId, minPrice, maxPrice, status, outOfStock,
                effectiveIncludeDeleted, pageable);

        return products.map(this::toSummary);
    }

    @Override
    @Transactional(readOnly = true)
    public List<BestSellingProductResponse> getBestSellers(int days, int limit, UUID categoryId) {
        int d = Math.max(1, Math.min(days, 365));
        int l = Math.max(1, Math.min(limit, 20));
        LocalDateTime from = LocalDateTime.now().minusDays(d);

        // Lấy dư (x3) vì một số sản phẩm có thể đã ngừng bán / hết hàng
        Map<UUID, Long> sold = new LinkedHashMap<>();
        for (Object[] row : orderDetailRepository.findTopSoldProducts(from, categoryId, PageRequest.of(0, l * 3))) {
            sold.put((UUID) row[0], ((Number) row[1]).longValue());
        }
        if (sold.isEmpty()) return List.of();

        Map<UUID, Product> byId = productRepository.findAllById(sold.keySet()).stream()
                .collect(Collectors.toMap(Product::getProductId, Function.identity()));

        return sold.entrySet().stream()
                .map(e -> {
                    Product p = byId.get(e.getKey());
                    // Chỉ đề xuất sản phẩm khách mua được: đang bán, còn hàng, chưa xóa
                    if (p == null || p.getStatus() != ProductStatus.ACTIVE || p.getStock() == null || p.getStock() <= 0) return null;
                    return new BestSellingProductResponse(toSummary(p), e.getValue());
                })
                .filter(Objects::nonNull)
                .limit(l)
                .toList();
    }

    private Product findProduct(UUID productId) {
        return productRepository.findById(productId)
                .orElseThrow(() -> new AppException(ErrorCode.PRODUCT_NOT_FOUND));
    }

    private ProductSummaryResponse toSummary(Product p) {
        String primaryImageUrl = p.getImages().stream()
                .filter(img -> Boolean.TRUE.equals(img.getIsPrimary()))
                .map(ProductImage::getImageUrl)
                .findFirst()
                .orElse(null);

        return ProductSummaryResponse.builder()
                .productId(p.getProductId())
                .name(p.getName())
                .price(p.getPrice())
                .stock(p.getStock())
                .outOfStockNow(p.getStock() == 0)
                .status(p.getStatus())
                .brandName(p.getBrand().getBrandName())
                .categoryName(p.getCategory().getCategoryName())
                .primaryImageUrl(primaryImageUrl)
                .hasVariants(p.hasVariants())
                .createdAt(p.getCreatedAt())
                .build();
    }

    private ProductResponse toResponse(Product p) {
        return new ProductResponse(
                p.getProductId(), p.getName(), p.getDescription(),
                p.getPrice(), p.getStock(), p.getStatus(),
                p.getBrand().getBrandId(), p.getBrand().getBrandName(),
                p.getCategory().getCategoryId(), p.getCategory().getCategoryName(),
                p.getCreatedAt());
    }

    private void syncStockStatus(Product product) {
        if (product.getStatus() == ProductStatus.INACTIVE) return;
        product.setStatus(product.getStock() == 0 ? ProductStatus.OUT_OF_STOCK : ProductStatus.ACTIVE);
    }
}