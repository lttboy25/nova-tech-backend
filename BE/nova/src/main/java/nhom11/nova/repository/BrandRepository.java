package nhom11.nova.repository;

import nhom11.nova.entity.Brand;
import nhom11.nova.enums.BrandStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.UUID;

/**
 * MODULE 1 (existsByBrandNameIgnoreCase — suy luận lại)
 * MODULE 2 (existsByBrandNameIgnoreCaseAndBrandIdNot)
 * MODULE 5 (search — tìm kiếm + phân trang)
 */
public interface BrandRepository extends JpaRepository<Brand, UUID> {

    boolean existsByBrandNameIgnoreCase(String brandName);

    boolean existsByBrandNameIgnoreCaseAndBrandIdNot(String brandName, UUID brandId);

    @Query("""
            SELECT b FROM Brand b
            WHERE LOWER(b.brandName) LIKE LOWER(CONCAT('%', :keyword, '%'))
              AND (:status IS NULL OR b.brandStatus = :status)
            """)
    Page<Brand> search(@Param("keyword") String keyword,
                       @Param("status") BrandStatus status,
                       Pageable pageable);
}
