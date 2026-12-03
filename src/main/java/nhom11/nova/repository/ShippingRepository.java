package nhom11.nova.repository;

import nhom11.nova.entity.Shipping;
import nhom11.nova.enums.ShippingStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface ShippingRepository extends JpaRepository<Shipping, UUID> {
    Optional<Shipping> findByOrder_OrderId(String orderId);
    Page<Shipping> findByStatus(ShippingStatus status, Pageable pageable);

    /**
     * Danh sách vận đơn cho Manager: lọc trạng thái (null = tất cả) và từ khóa (null = bỏ qua).
     * Từ khóa khớp một phần mã vận đơn, mã đơn, tên hoặc số điện thoại người nhận (không phân biệt hoa thường).
     * :kw truyền vào đã ở dạng "%abc%" và chữ thường.
     */
    @Query("""
            SELECT s FROM Shipping s JOIN s.order o
            WHERE (:status IS NULL OR s.status = :status)
              AND (:kw IS NULL
                   OR LOWER(s.trackingNumber) LIKE :kw
                   OR LOWER(o.orderId) LIKE :kw
                   OR LOWER(s.recipientName) LIKE :kw
                   OR s.recipientPhone LIKE :kw)
            """)
    Page<Shipping> search(@Param("status") ShippingStatus status,
                          @Param("kw") String keyword,
                          Pageable pageable);
}
