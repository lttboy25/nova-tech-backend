package nhom11.nova.service;

import nhom11.nova.dto.category.*;
import org.springframework.data.domain.Page;

import java.util.List;
import java.util.UUID;

public interface CategoryService {
    CategoryResponse createCategory(CategoryCreateRequest request);

    CategoryResponse updateInfoCategory(CategoryUpdateInfoRequest request);

    CategoryResponse updateStatusCategory(CategoryUpdateStatus request);

    void removeCategoryById(UUID id);

    Page<CategoryResponse> getCategories(String search, int page, int size);

    CategoryResponse getCategoryById(UUID id);

    List<ProductInCategoryResponse> getProductsByCategory(UUID categoryId);
}
