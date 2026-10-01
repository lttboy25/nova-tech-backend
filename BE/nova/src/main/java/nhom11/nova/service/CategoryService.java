package nhom11.nova.service;

import nhom11.nova.dto.auth.response.Response;
import nhom11.nova.dto.category.*;
import org.springframework.data.domain.Page;

import java.util.List;
import java.util.UUID;

public interface CategoryService {
    Response<CategoryResponse> createCategory(CategoryCreateRequest categoryCreateRequest);

    Response<CategoryResponse> updateInfoCategory(CategoryUpdateInfoRequest categoryUpdateInfoRequest);

    Response<CategoryResponse> updateStatusCategory(CategoryUpdateStatus categoryUpdateStatus);

    Response<Void> removeCategoryById(UUID id);

    Response<Page<CategoryResponse>> getCategories(String search, int page, int size);

    Response<CategoryResponse> getCategoryById(UUID id);

    Response<List<ProductInCategoryResponse>> getProductsByCategory(UUID categoryId);
}
