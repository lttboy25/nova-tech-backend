package nhom11.nova.repository;

import nhom11.nova.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

/**
 * nova
 * Author: Phi Hoàng
 * Date: 11/09/2026
 */
@Repository
public interface ProductRepository extends JpaRepository<Product, UUID> {
}
