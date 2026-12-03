package nhom11.nova.repository;

import nhom11.nova.entity.Category;
import nhom11.nova.enums.CategoryStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface CategoryRepository extends JpaRepository<Category, UUID> {
    boolean existsByCategoryNameIgnoreCase(String name);
    boolean existsByCategoryNameIgnoreCaseAndCategoryIdNot(String name, UUID id);

    @Query("""
    select c from Category c
    where (:status is null or c.status = :status)
      and lower(c.categoryName) like lower(concat('%', :keyword, '%'))
    """)
    Page<Category> search(@Param("keyword") String keyword,
                          @Param("status") CategoryStatus status,
                          Pageable pageable);
}
