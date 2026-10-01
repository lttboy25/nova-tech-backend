package nhom11.nova.repository;

import nhom11.nova.entity.Product;
import nhom11.nova.enums.ProductStatus;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * nova
 * Author: Phi Hoàng
 * Date: 11/09/2026
 */
@Repository
public interface ProductRepository extends JpaRepository<Product, UUID> {

    boolean existsByCategory_CategoryId(UUID categoryId);

    List<Product> findByCategory_CategoryIdAndStatus(UUID categoryId, ProductStatus status);
    List<Product> findByStockLessThanEqualOrderByStockAsc(int threshold);

}
