package nhom11.nova.service.impl;

import lombok.RequiredArgsConstructor;
import nhom11.nova.dto.category.CategoryCreateRequest;
import nhom11.nova.dto.category.CategoryResponse;
import nhom11.nova.dto.category.CategoryUpdateInfoRequest;
import nhom11.nova.dto.category.CategoryUpdateStatus;
import nhom11.nova.dto.category.ProductInCategoryResponse;
import nhom11.nova.entity.Category;
import nhom11.nova.entity.Product;
import nhom11.nova.enums.ProductStatus;
import nhom11.nova.exception.AppException;
import nhom11.nova.exception.ErrorCode;
import nhom11.nova.repository.CategoryRepository;
import nhom11.nova.repository.ProductRepository;
import nhom11.nova.service.CategoryService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    @Override
    public CategoryResponse createCategory(CategoryCreateRequest request) {
        if (categoryRepository.existsByCategoryName(request.getCategoryName())) {
            throw new AppException(ErrorCode.CATEGORY_ALREADY_EXISTS);
        }

        Category category = Category.builder()
                .categoryName(request.getCategoryName())
                .description(request.getDescription())
                .status(request.getStatus())
                .createAt(LocalDate.now())
                .updateAt(LocalDate.now())
                .build();

        categoryRepository.save(category);
        return toResponse(category);
    }

    @Override
    public CategoryResponse updateInfoCategory(CategoryUpdateInfoRequest request) {
        Category category = findCategoryOrThrow(request.getCateId());

        category.setCategoryName(request.getCategoryName());
        category.setDescription(request.getDescription());
        category.setUpdateAt(LocalDate.now());

        categoryRepository.save(category);
        return toResponse(category);
    }

    @Override
    public CategoryResponse updateStatusCategory(CategoryUpdateStatus request) {
        Category category = findCategoryOrThrow(request.getCateId());

        category.setStatus(request.getStatus());
        category.setUpdateAt(LocalDate.now());
        categoryRepository.save(category);
        return toResponse(category);
    }

    @Override
    public void removeCategoryById(UUID id) {
        Category category = findCategoryOrThrow(id);

        if (productRepository.existsByCategory_CategoryId(id)) {
            throw new AppException(ErrorCode.CATEGORY_IN_USE);
        }

        categoryRepository.delete(category);
    }

    @Override
    public Page<CategoryResponse> getCategories(String search, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("categoryName").ascending());

        Page<Category> categoryPage = (search == null || search.isBlank())
                ? categoryRepository.findAll(pageable)
                : categoryRepository.findByCategoryNameContainingIgnoreCase(search, pageable);

        return categoryPage.map(this::toResponse);
    }

    @Override
    public CategoryResponse getCategoryById(UUID id) {
        return toResponse(findCategoryOrThrow(id));
    }

    @Override
    public List<ProductInCategoryResponse> getProductsByCategory(UUID categoryId) {
        if (!categoryRepository.existsById(categoryId)) {
            throw new AppException(ErrorCode.CATEGORY_NOT_FOUND);
        }

        List<Product> products = productRepository.findByCategory_CategoryIdAndStatus(
                categoryId, ProductStatus.ACTIVE);

        return products.stream()
                .map(product -> ProductInCategoryResponse.builder()
                        .name(product.getName())
                        .description(product.getDescription())
                        .price(product.getPrice())
                        .stock(product.getStock())
                        .status(product.getStatus())
                        .build())
                .toList();
    }

    private Category findCategoryOrThrow(UUID id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.CATEGORY_NOT_FOUND));
    }

    private CategoryResponse toResponse(Category category) {
        return CategoryResponse.builder()
                .categoryId(category.getCategoryId())
                .categoryName(category.getCategoryName())
                .description(category.getDescription())
                .status(category.getStatus())
                .productCount(productRepository.countByCategory_CategoryId(category.getCategoryId()))
                .updateAt(category.getUpdateAt())
                .createAt(category.getCreateAt())
                .build();
    }
}
