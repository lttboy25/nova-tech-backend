package nhom11.nova.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import nhom11.nova.dto.auth.response.Response;
import nhom11.nova.dto.category.CategoryCreateRequest;
import nhom11.nova.dto.category.CategoryResponse;
import nhom11.nova.dto.category.CategoryUpdateInfoRequest;
import nhom11.nova.dto.category.ProductInCategoryResponse;
import nhom11.nova.enums.CategoryStatus;
import nhom11.nova.exception.AppException;
import nhom11.nova.exception.ErrorCode;
import nhom11.nova.service.impl.CategoryServiceImpl;
import org.springframework.data.domain.Page;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryServiceImpl categoryService;

    @PreAuthorize("hasRole('MANAGER')")
    @PostMapping
    public Response<CategoryResponse> createCategory(@Valid @RequestBody CategoryCreateRequest request) {
        return Response.success("Tạo danh mục thành công", categoryService.createCategory(request));
    }

    @PreAuthorize("hasRole('MANAGER')")
    @PutMapping("/{id}")
    public Response<CategoryResponse> updateInfoCategory(@PathVariable("id") UUID id, @Valid @RequestBody CategoryUpdateInfoRequest request) {
        return Response.success("Cập nhật danh mục thành công", categoryService.updateInfoCategory(id, request));
    }

    @PreAuthorize("hasRole('MANAGER')")
    @PutMapping("/{id}/active")
    public Response<CategoryResponse> activeCategory(@PathVariable("id") UUID id) {
        CategoryResponse result = categoryService.updateStatusCategory(id, CategoryStatus.ACTIVE);
        return Response.success("Kích hoạt danh mục thành công", result);
    }

    @PreAuthorize("hasRole('MANAGER')")
    @PutMapping("/{id}/inactive")
    public Response<CategoryResponse> inactiveCategory(@PathVariable("id") UUID id) {
        CategoryResponse result = categoryService.updateStatusCategory(id, CategoryStatus.INACTIVE);
        return Response.success("Vô hiệu hóa danh mục thành công", result);
    }

    @PreAuthorize("hasRole('MANAGER')")
    @DeleteMapping("/{id}")
    public Response<Void> removeCategoryById(@PathVariable UUID id) {
        categoryService.removeCategoryById(id);
        return Response.success("Xóa danh mục thành công", null);
    }

    // ===== 3 API đọc bên dưới là công khai nhưng kết quả phụ thuộc vai trò =====
    //   MANAGER          : thấy cả danh mục ACTIVE và INACTIVE
    //   vai trò khác/khách: chỉ thấy ACTIVE (INACTIVE coi như không tồn tại)

    @GetMapping
    public Response<Page<CategoryResponse>> getCategories(
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) CategoryStatus categoryStatus
    ) {
        // Không phải MANAGER: bỏ qua categoryStatus do client gửi, luôn ép ACTIVE
        CategoryStatus effectiveStatus = isManager() ? categoryStatus : CategoryStatus.ACTIVE;
        return Response.success("Lấy danh sách danh mục thành công",
                categoryService.getCategories(search, page, size, effectiveStatus));
    }

    @GetMapping("/{id}")
    public Response<CategoryResponse> getCategoryById(@PathVariable UUID id) {
        CategoryResponse category = categoryService.getCategoryById(id);
        requireVisible(category);
        return Response.success("Lấy thông tin danh mục thành công", category);
    }

    @GetMapping("/{id}/products")
    public Response<List<ProductInCategoryResponse>> getProductsByCategory(@PathVariable UUID id) {
        boolean manager = isManager();
        if (!manager) {
            requireVisible(categoryService.getCategoryById(id));
        }

        List<ProductInCategoryResponse> products = categoryService.getProductsByCategory(id);
        if (!manager) {
            // So sánh theo tên enum để không phụ thuộc cách khai báo của ProductStatus
            products = products.stream()
                    .filter(p -> p.getStatus() != null && "ACTIVE".equals(p.getStatus().name()))
                    .toList();
        }
        return Response.success("Lấy danh sách sản phẩm theo danh mục thành công", products);
    }

    /** Danh mục đang ẩn: người không phải MANAGER nhận 404 như thể nó không tồn tại (không lộ sự tồn tại). */
    private void requireVisible(CategoryResponse category) {
        if (!isManager() && category.getStatus() != CategoryStatus.ACTIVE) {
            throw new AppException(ErrorCode.CATEGORY_NOT_FOUND);
        }
    }

    /** Người gọi có quyền MANAGER không (khớp với hasRole('MANAGER') => authority ROLE_MANAGER). */
    private boolean isManager() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth != null
                && auth.isAuthenticated()
                && auth.getAuthorities().stream().anyMatch(a -> "ROLE_MANAGER".equals(a.getAuthority()));
    }
}