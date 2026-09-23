package nhom11.nova.repository;

import nhom11.nova.entity.Cart;
import nhom11.nova.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

/**
 * nova
 * Author: Phi Hoàng
 * Date: 10/09/2026
 */
@Repository
public interface CartRepository extends JpaRepository<Cart, UUID> {
    Optional<Cart> findByUser(User user);

    boolean existsByUser(User user);
}
