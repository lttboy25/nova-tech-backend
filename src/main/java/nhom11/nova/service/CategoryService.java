package nhom11.nova.service;

import nhom11.nova.dto.category.*;
import nhom11.nova.enums.CategoryStatus;
import org.springframework.data.domain.Page;

import java.util.List;
import java.util.UUID;

public interface CategoryService {
    CategoryResponse createCategory(CategoryCreateRequest request);

    CategoryResponse updateInfoCategory(UUID cateId, CategoryUpdateInfoRequest request);

    CategoryResponse updateStatusCategory(UUID id, CategoryStatus status);

    void removeCategoryById(UUID id);

    Page<CategoryResponse> getCategories(String search, int page, int size, CategoryStatus categoryStatus);

    CategoryResponse getCategoryById(UUID id);

    List<ProductInCategoryResponse> getProductsByCategory(UUID categoryId);
}
