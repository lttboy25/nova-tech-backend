package nhom11.nova.service;

import nhom11.nova.dto.auth.response.Responsed;
import nhom11.nova.dto.category.*;
import org.springframework.data.domain.Page;

import java.util.List;
import java.util.UUID;

public interface CategoryService {
    Responsed<CategoryResponse> createCategory(CategoryCreateRequest categoryCreateRequest);

    Responsed<CategoryResponse> updateInfoCategory(CategoryUpdateInfoRequest categoryUpdateInfoRequest);

    Responsed<CategoryResponse> updateStatusCategory(CategoryUpdateStatus categoryUpdateStatus);

    Responsed<Void> removeCategoryById(UUID id);

    Responsed<Page<CategoryResponse>> getCategories(String search, int page, int size);

    Responsed<CategoryResponse> getCategoryById(UUID id);

    Responsed<List<ProductInCategoryResponse>> getProductsByCategory(UUID categoryId);
}
