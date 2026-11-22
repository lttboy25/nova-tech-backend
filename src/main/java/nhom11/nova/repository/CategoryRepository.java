package nhom11.nova.repository;

import java.util.Optional;
import java.util.UUID;

import nhom11.nova.enums.CategoryStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import nhom11.nova.entity.Category;

@Repository
public interface CategoryRepository extends JpaRepository<Category, UUID> {
    Optional<Category> findByCategoryName(String categoryName);

    boolean existsByCategoryName(String categoryName);

    Page<Category> findByCategoryNameContainingIgnoreCase(String keyword, Pageable pageable);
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
