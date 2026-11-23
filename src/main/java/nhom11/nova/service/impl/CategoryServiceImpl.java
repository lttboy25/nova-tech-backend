package nhom11.nova.service.impl;

import lombok.RequiredArgsConstructor;
import nhom11.nova.dto.category.CategoryCreateRequest;
import nhom11.nova.dto.category.CategoryResponse;
import nhom11.nova.dto.category.CategoryUpdateInfoRequest;
import nhom11.nova.dto.category.CategoryUpdateStatus;
import nhom11.nova.dto.category.ProductInCategoryResponse;
import nhom11.nova.entity.Category;
import nhom11.nova.entity.Product;
import nhom11.nova.enums.CategoryStatus;
import nhom11.nova.enums.ProductStatus;
import nhom11.nova.enums.UserRole;
import nhom11.nova.exception.AppException;
import nhom11.nova.exception.ErrorCode;
import nhom11.nova.repository.CategoryRepository;
import nhom11.nova.repository.ProductRepository;
import nhom11.nova.service.CategoryService;
import nhom11.nova.service.UserService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final UserService userService;

    @Override
    public CategoryResponse createCategory(CategoryCreateRequest request) {
        String name = request.getCategoryName().trim();
        if (categoryRepository.existsByCategoryNameIgnoreCase(name)) {
            throw new AppException(ErrorCode.CATEGORY_ALREADY_EXISTS);
        }

        Category category = Category.builder()
                .categoryName(request.getCategoryName())
                .description(request.getDescription())
                .status(CategoryStatus.ACTIVE)
                .createAt(LocalDate.now())
                .updateAt(LocalDate.now())
                .build();

        categoryRepository.save(category);
        return toResponse(category);
    }

    @Override
    public CategoryResponse updateInfoCategory(UUID cateId, CategoryUpdateInfoRequest request) {
        Category category = findCategoryOrThrow(cateId);
        String name = request.getCategoryName().trim();
        if (categoryRepository.existsByCategoryNameIgnoreCaseAndCategoryIdNot(name, cateId)) {
            throw new AppException(ErrorCode.CATEGORY_NAME_ALREADY_EXISTS);
        }

        category.setCategoryName(name);
        category.setDescription(request.getDescription());
        category.setUpdateAt(LocalDate.now());

        categoryRepository.save(category);
        return toResponse(category);
    }

    @Override
    public CategoryResponse updateStatusCategory(UUID id, CategoryStatus status) {
        Category category = findCategoryOrThrow(id);
        category.setStatus(status);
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
    public Page<CategoryResponse> getCategories(String search, int page, int size, CategoryStatus categoryStatus) {
        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 100),
                Sort.by("categoryName").ascending());
        String keyword = (search == null) ? "" : search.trim();
        // Khách / CUSTOMER chỉ thấy danh mục ACTIVE; MANAGER lọc tuỳ ý theo categoryStatus
        CategoryStatus status = isManager() ? categoryStatus : CategoryStatus.ACTIVE;
        return categoryRepository.search(keyword, status, pageable).map(this::toResponse);
    }

    @Override
    public CategoryResponse getCategoryById(UUID id) {

        Category category = findCategoryOrThrow(id);
        return toResponse(category);
    }

    @Override
    public List<ProductInCategoryResponse> getProductsByCategory(UUID categoryId) {
        if (!categoryRepository.existsById(categoryId)) {
            throw new AppException(ErrorCode.CATEGORY_NOT_FOUND);
        }
        // Trang công khai: chỉ trả sản phẩm đang bán
        List<Product> products = productRepository.findByCategory_CategoryIdAndStatus(categoryId, ProductStatus.ACTIVE);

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

    private boolean isManager() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth != null && auth.getAuthorities().stream()
                .anyMatch(a -> "ROLE_MANAGER".equals(a.getAuthority()));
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
