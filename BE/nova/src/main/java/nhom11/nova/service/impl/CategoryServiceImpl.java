package nhom11.nova.service.impl;

import java.util.List;
import java.util.UUID;

import nhom11.nova.service.CategoryService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import nhom11.nova.dto.auth.response.Response;
import nhom11.nova.dto.category.CategoryCreateRequest;
import nhom11.nova.dto.category.CategoryResponse;
import nhom11.nova.dto.category.CategoryUpdateInfoRequest;
import nhom11.nova.dto.category.CategoryUpdateStatus;
import nhom11.nova.dto.category.ProductInCategoryResponse;
import nhom11.nova.entity.Category;
import nhom11.nova.entity.Product;
import nhom11.nova.enums.ProductStatus;
import nhom11.nova.repository.CategoryRepository;
import nhom11.nova.repository.ProductRepository;

@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {

        private final CategoryRepository categoryRepository;
        private final ProductRepository productRepository;

        @Override
        public Response<CategoryResponse> createCategory(CategoryCreateRequest categoryCreateRequest) {
                if (categoryRepository.existsByCategoryName(categoryCreateRequest.getCategoryName())) {
                        return Response.<CategoryResponse>builder()
                                        .code(409)
                                        .message("The category existed!")
                                        .result(null)
                                        .build();
                }

                Category category = Category
                                .builder()
                                .categoryName(categoryCreateRequest.getCategoryName())
                                .description(categoryCreateRequest.getDescription())
                                .status(categoryCreateRequest.getStatus())
                                .build();

                categoryRepository.save(category);
                return Response.<CategoryResponse>builder()
                                .code(200)
                                .message("Create successfully")
                                .result(
                                                CategoryResponse.builder()
                                                                .categoryName(category.getCategoryName())
                                                                .description(category.getDescription())
                                                                .status(category.getStatus())
                                                                .build())
                                .build();
        }

        @Override
        public Response<CategoryResponse> updateInfoCategory(CategoryUpdateInfoRequest categoryUpdateInfoRequest) {
                Category category = categoryRepository.findById(categoryUpdateInfoRequest.getCateId()).orElse(null);

                if (category == null) {
                        return Response.<CategoryResponse>builder()
                                        .code(404)
                                        .message("Category not found")
                                        .result(null)
                                        .build();
                }

                category.setCategoryName(categoryUpdateInfoRequest.getCategoryName());
                category.setDescription(categoryUpdateInfoRequest.getDescription());

                categoryRepository.save(category);
                return Response.<CategoryResponse>builder()
                                .code(200)
                                .message("Update successfully")
                                .result(
                                                CategoryResponse.builder()
                                                                .categoryName(category.getCategoryName())
                                                                .description(category.getDescription())
                                                                .status(category.getStatus())
                                                                .build())
                                .build();
        }

        @Override
        public Response<CategoryResponse> updateStatusCategory(CategoryUpdateStatus categoryUpdateStatus) {
                Category category = categoryRepository.findById(categoryUpdateStatus.getCateId()).orElse(null);

                if (category == null) {
                        return Response.<CategoryResponse>builder()
                                        .code(404)
                                        .message("Category not found")
                                        .result(null)
                                        .build();
                }

                category.setStatus(categoryUpdateStatus.getStatus());

                categoryRepository.save(category);
                return Response.<CategoryResponse>builder()
                                .code(200)
                                .message("Update successfully")
                                .result(
                                                CategoryResponse.builder()
                                                                .categoryName(category.getCategoryName())
                                                                .description(category.getDescription())
                                                                .status(category.getStatus())
                                                                .build())
                                .build();
        }

        @Override
        public Response<Void> removeCategoryById(UUID id) {

                Category category = categoryRepository.findById(id).orElse(null);

                if (category == null) {
                        return Response.<Void>builder()
                                        .code(404)
                                        .message("Category not found")
                                        .result(null)
                                        .build();
                }

                boolean existedProductInCategory = productRepository.existsByCategory_CategoryId(id);

                if (existedProductInCategory) {
                        return Response.<Void>builder()
                                        .code(400)
                                        .message("Cannot delete category: products still exist in this category")
                                        .result(null)
                                        .build();
                }

                categoryRepository.delete(category);
                return Response.<Void>builder()
                                .code(200)
                                .message("Delete category successfully")
                                .result(null)
                                .build();
        }

        @Override
        public Response<Page<CategoryResponse>> getCategories(String search, int page, int size) {
                Pageable pageable = PageRequest.of(page, size, Sort.by("categoryName").ascending());

                Page<Category> categoryPage = (search == null || search.isBlank())
                                ? categoryRepository.findAll(pageable)
                                : categoryRepository.findByCategoryNameContainingIgnoreCase(search, pageable);

                Page<CategoryResponse> responsePage = categoryPage.map(category -> CategoryResponse.builder()
                                .categoryName(category.getCategoryName())
                                .description(category.getDescription())
                                .status(category.getStatus())
                                .build());

                return Response.<Page<CategoryResponse>>builder()
                                .code(200)
                                .message("Get categories successfully")
                                .result(responsePage)
                                .build();
        }

        @Override
        public Response<CategoryResponse> getCategoryById(UUID id) {
                Category category = categoryRepository.findById(id).orElse(null);

                if (category == null) {
                        return Response.<CategoryResponse>builder()
                                        .code(404)
                                        .message("Category not found")
                                        .result(null)
                                        .build();
                }

                return Response.<CategoryResponse>builder()
                                .code(200)
                                .message("")
                                .result(
                                                CategoryResponse.builder()
                                                                .categoryName(category.getCategoryName())
                                                                .description(category.getDescription())
                                                                .status(category.getStatus())
                                                                .build())
                                .build();
        }

        @Override
        public Response<List<ProductInCategoryResponse>> getProductsByCategory(UUID categoryId) {
                boolean categoryExists = categoryRepository.existsById(categoryId);

                if (!categoryExists) {
                        return Response.<List<ProductInCategoryResponse>>builder()
                                        .code(404)
                                        .message("Category not existed")
                                        .result(null)
                                        .build();
                }

                List<Product> products = productRepository.findByCategory_CategoryIdAndStatus(
                                categoryId, ProductStatus.ACTIVE);

                List<ProductInCategoryResponse> productResponses = products.stream()
                                .map(product -> ProductInCategoryResponse.builder()
                                                .name(product.getName())
                                                .description(product.getDescription())
                                                .price(product.getPrice())
                                                .stock(product.getStock())
                                                .status(product.getStatus())
                                                .build())
                                .toList();

                return Response.<List<ProductInCategoryResponse>>builder()
                                .code(200)
                                .message("Get categories by product successfully")
                                .result(productResponses)
                                .build();
        }

}
