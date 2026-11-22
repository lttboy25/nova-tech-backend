package nhom11.nova.repository;

import jakarta.persistence.LockModeType;
import nhom11.nova.entity.Product;
import nhom11.nova.enums.ProductStatus;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * nova
 * Author: Phi Hoàng
 * Date: 11/09/2026
 */
@Repository
public interface ProductRepository extends JpaRepository<Product, UUID> {
    boolean existsByNameIgnoreCaseAndBrand_BrandId(String name, UUID brandId);

    boolean existsByNameIgnoreCaseAndBrand_BrandIdAndProductIdNot(String name, UUID brandId, UUID productId);

    long countByBrand_BrandId(UUID brandId);

    @EntityGraph(attributePaths = {"brand", "category"})
    List<Product> findByBrand_BrandId(UUID brandId, Sort sort);

    boolean existsByCategory_CategoryId(UUID categoryId);

    List<Product> findByCategory_CategoryIdAndStatus(UUID categoryId, ProductStatus status);
    List<Product> findByStockLessThanEqualOrderByStockAsc(int threshold);

    @EntityGraph(attributePaths = {"brand", "category", "images"})
    Optional<Product> findWithDetailsByProductId(UUID productId);

    Page<Product> findByStatusNot(ProductStatus status, Pageable pageable);
    @Override
    Page<Product> findAll(Pageable pageable);

    @Query("""
    SELECT p FROM Product p
    WHERE (:includeDeleted = true OR p.status <> nhom11.nova.enums.ProductStatus.INACTIVE)
    AND (:keyword IS NULL
         OR LOWER(p.name) LIKE LOWER(CONCAT('%', :keyword, '%'))
         OR LOWER(p.description) LIKE LOWER(CONCAT('%', :keyword, '%')))
    AND (:categoryId IS NULL OR p.category.categoryId = :categoryId)
    AND (:brandId IS NULL OR p.brand.brandId = :brandId)
    AND (:minPrice IS NULL OR p.price >= :minPrice)
    AND (:maxPrice IS NULL OR p.price <= :maxPrice)
    AND (:status IS NULL OR p.status = :status)
    AND (:outOfStock IS NULL OR (:outOfStock = true AND p.stock = 0) OR (:outOfStock = false AND p.stock > 0))
    """)
    Page<Product> searchProducts(
            @Param("keyword") String keyword,
            @Param("categoryId") UUID categoryId,
            @Param("brandId") UUID brandId,
            @Param("minPrice") BigDecimal minPrice,
            @Param("maxPrice") BigDecimal maxPrice,
            @Param("status") ProductStatus status,
            @Param("outOfStock") Boolean outOfStock,
            @Param("includeDeleted") boolean includeDeleted,
            Pageable pageable);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Product p where p.productId = :id")
    Optional<Product> findByIdForUpdate(@Param("id") UUID id);
    Long countByCategory_CategoryId(UUID categoryId);
    List<Product> findProductsByCategory_CategoryId(UUID id);
}
