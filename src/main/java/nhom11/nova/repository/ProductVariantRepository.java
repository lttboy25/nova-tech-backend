package nhom11.nova.repository;

import jakarta.persistence.LockModeType;
import nhom11.nova.entity.ProductVariant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ProductVariantRepository extends JpaRepository<ProductVariant, UUID> {

    List<ProductVariant> findByProduct_ProductIdOrderBySortOrderAscCreatedAtAsc(UUID productId);

    /** Khóa dòng biến thể khi đặt hàng / hoàn kho (giống ProductRepository.findByIdForUpdate) */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT v FROM ProductVariant v WHERE v.variantId = :id")
    Optional<ProductVariant> findByIdForUpdate(@Param("id") UUID id);

    @Query("SELECT COUNT(od) > 0 FROM OrderDetail od WHERE od.variant.variantId = :id")
    boolean isUsedInOrders(@Param("id") UUID variantId);

    /** Biến thể bị xóa / ngừng bán -> bỏ khỏi giỏ hàng của mọi khách */
    @Modifying
    @Query("DELETE FROM CartItem ci WHERE ci.variant.variantId = :id")
    int removeFromCarts(@Param("id") UUID variantId);
}
