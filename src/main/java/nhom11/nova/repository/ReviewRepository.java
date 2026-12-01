package nhom11.nova.repository;

import nhom11.nova.entity.Review;
import nhom11.nova.enums.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ReviewRepository extends JpaRepository<Review, UUID> {

    @EntityGraph(attributePaths = {"user"})
    Page<Review> findByProduct_ProductId(UUID productId, Pageable pageable);

    @EntityGraph(attributePaths = {"user"})
    Page<Review> findByProduct_ProductIdAndRating(UUID productId, Integer rating, Pageable pageable);

    @EntityGraph(attributePaths = {"user", "product"})
    Optional<Review> findByProduct_ProductIdAndUser_Id(UUID productId, UUID userId);

    boolean existsByProduct_ProductIdAndUser_Id(UUID productId, UUID userId);

    /** Mỗi dòng: [rating (Integer), số lượng (Long)] */
    @Query("SELECT r.rating, COUNT(r) FROM Review r WHERE r.product.productId = :productId GROUP BY r.rating")
    List<Object[]> countByRating(@Param("productId") UUID productId);

    /** Manager: tất cả đánh giá, lọc theo số sao và từ khóa (tên sản phẩm, tên / email khách). kw đã ở dạng "%abc%" */
    @EntityGraph(attributePaths = {"user", "product"})
    @Query(value = """
            SELECT r FROM Review r JOIN r.product p JOIN r.user u
            WHERE (:rating IS NULL OR r.rating = :rating)
              AND (:kw IS NULL OR LOWER(p.name) LIKE :kw OR LOWER(u.fullName) LIKE :kw
                   OR LOWER(u.email) LIKE :kw OR LOWER(r.comment) LIKE :kw)
            """,
            countQuery = """
            SELECT COUNT(r) FROM Review r JOIN r.product p JOIN r.user u
            WHERE (:rating IS NULL OR r.rating = :rating)
              AND (:kw IS NULL OR LOWER(p.name) LIKE :kw OR LOWER(u.fullName) LIKE :kw
                   OR LOWER(u.email) LIKE :kw OR LOWER(r.comment) LIKE :kw)
            """)
    Page<Review> search(@Param("rating") Integer rating, @Param("kw") String kw, Pageable pageable);

    /** Một dòng duy nhất: [điểm trung bình (Double, null nếu chưa có), tổng số đánh giá (Long)] */
    @Query("SELECT AVG(r.rating), COUNT(r) FROM Review r WHERE r.product.productId = :productId")
    List<Object[]> ratingStats(@Param("productId") UUID productId);

    /** Khách đã nhận (DELIVERED) ít nhất một đơn có sản phẩm này chưa */
    @Query("""
            SELECT COUNT(od) > 0 FROM OrderDetail od
            WHERE od.order.user.id = :userId
              AND od.product.productId = :productId
              AND od.order.status = :status
            """)
    boolean hasPurchased(@Param("userId") UUID userId,
                         @Param("productId") UUID productId,
                         @Param("status") OrderStatus status);
}
