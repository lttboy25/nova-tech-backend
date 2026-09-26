package nhom11.nova.thieu.repository;

import nhom11.nova.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ProductRepository extends JpaRepository<Product, UUID> {
    List<Product> findByStockLessThanEqualOrderByStockAsc(int threshold);
}
