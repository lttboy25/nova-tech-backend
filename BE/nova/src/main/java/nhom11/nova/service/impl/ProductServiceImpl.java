package nhom11.nova.service.impl;

import lombok.RequiredArgsConstructor;
import nhom11.nova.ai.event.AiEventPublisher;
import nhom11.nova.ai.event.InteractionType;
import nhom11.nova.dto.product.*;
import nhom11.nova.entity.Brand;
import nhom11.nova.entity.Category;
import nhom11.nova.entity.Product;
import nhom11.nova.entity.ProductImage;
import nhom11.nova.enums.BrandStatus;
import nhom11.nova.enums.ProductStatus;
import nhom11.nova.enums.StockAjustmentType;
import nhom11.nova.exception.brand.BrandNotFoundException;
import nhom11.nova.exception.brand.BrandStatusConflictException;
import nhom11.nova.exception.category.CategoryNotFoundException;
import nhom11.nova.exception.product.InsufficientStockException;
import nhom11.nova.exception.product.InvalidPriceRangeException;
import nhom11.nova.exception.product.ProductAlreadyExistsException;
import nhom11.nova.exception.product.ProductNotFoundException;
import nhom11.nova.repository.BrandRepository;
import nhom11.nova.repository.CategoryRepository;
import nhom11.nova.repository.ProductRepository;
import nhom11.nova.service.ProductService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * nova
 * Author: Phi Hoàng
 * Date: 08/09/2026
 */
@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final BrandRepository brandRepository;
    private final CategoryRepository categoryRepository;
    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of("price", "name", "createAt");

    private final AiEventPublisher aiEvents;
    @Override
    @Transactional
    public ProductResponse createProduct(ProductRequest request) {
        Brand brand = brandRepository.findById(request.brandId())
                .orElseThrow(() -> new BrandNotFoundException(request.brandId()));
        Category category = categoryRepository.findById(request.categoryId())
                .orElseThrow(() -> new CategoryNotFoundException(request.categoryId()));

        if (brand.getBrandStatus() != BrandStatus.ACTIVE) {
            throw new BrandStatusConflictException(
                    "Không thể thêm sản phẩm cho thương hiệu chưa ở trạng thái ACTIVE");
        }

        String name = request.name().trim();
        if (productRepository.existsByNameIgnoreCaseAndBrand_BrandId(name, brand.getBrandId())) {
            throw new ProductAlreadyExistsException(name);
        }

        Product product = Product.builder()
                .name(name)
                .description(request.description())
                .price(request.price())
                .stock(request.stock())
                .status(ProductStatus.ACTIVE)
                .brand(brand)
                .category(category)
                .build();

        ProductResponse saved = toResponse(productRepository.save(product));
        aiEvents.productChanged(saved.productId(), false);
        return saved;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductResponse> getProductsByBrand(UUID brandId) {
        if (!brandRepository.existsById(brandId)) {
            throw new BrandNotFoundException(brandId);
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
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ProductNotFoundException(productId));

        String name = request.name().trim();
        UUID brandId = product.getBrand().getBrandId();

        if (productRepository.existsByNameIgnoreCaseAndBrand_BrandIdAndProductIdNot(name, brandId, productId)) {
            throw new ProductAlreadyExistsException(name);
        }

        product.setName(name);
        product.setDescription(request.description());
        product.setPrice(request.price());
        product.setStock(request.stock());

        ProductResponse saved = toResponse(productRepository.save(product));
        aiEvents.productChanged(saved.productId(), false);
        return saved;
    }

    @Override
    public void deleteProduct(UUID productId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ProductNotFoundException(productId));

        if(product.getStatus() != ProductStatus.INACTIVE) {
            product.deactivate();
            productRepository.save(product);
        }
    }

    @Override
    public void restoreProduct(UUID productId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ProductNotFoundException(productId));

        if(product.getStatus() != ProductStatus.INACTIVE) {
            product.activate();
            productRepository.save(product);
        }
    }

    @Override
    public void adjustStock(UUID productId, StockAdjustmentRequest request) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ProductNotFoundException(productId));
        if(product.getStatus() == ProductStatus.INACTIVE){
            throw new ProductNotFoundException(productId);
        }
        int delta = request.getType() == StockAjustmentType.SALE
                ? -request.getQuantity()
                : request.getQuantity();
        try{
            product.updateStockProduct(delta);
        }catch (IllegalArgumentException ex){
            throw new InsufficientStockException(productId, product.getStock(), request.getQuantity());
        }
        productRepository.save(product);
    }

    @Override
    public ProductDetailResponse getProductDetail(UUID productId) {
        Product product = productRepository.findWithDetailsByProductId(productId)
                .orElseThrow(() -> new ProductNotFoundException(productId));
        aiEvents.interaction(productId, InteractionType.VIEW);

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
                                .build()
                        ).toList()
                ).createdAt(product.getCreatedAt())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProductSummaryResponse> getProducts(
            String keyword, UUID categoryId, UUID brandId,
            BigDecimal minPrice, BigDecimal maxPrice, ProductStatus status, Boolean outOfStock,
            int page, int size, String sortBy, String sortDir, boolean includeDeleted) {

        if (minPrice != null && maxPrice != null && minPrice.compareTo(maxPrice) > 0) {
            throw new InvalidPriceRangeException(minPrice, maxPrice);
        }

        String safeSortBy = ALLOWED_SORT_FIELDS.contains(sortBy) ? sortBy : "createdAt";
        Sort.Direction direction = "asc".equalsIgnoreCase(sortDir) ? Sort.Direction.ASC : Sort.Direction.DESC;
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, safeSortBy));

        String safeKeyword = (keyword == null || keyword.isBlank()) ? null : keyword.trim();
        boolean effectiveIncludeDeleted = includeDeleted || status == ProductStatus.INACTIVE;

        Page<Product> products = productRepository.searchProducts(
                safeKeyword, categoryId, brandId, minPrice, maxPrice, status, outOfStock,
                effectiveIncludeDeleted, pageable);

        return products.map(this::toSummary);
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
}