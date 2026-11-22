package nhom11.nova.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import nhom11.nova.dto.auth.response.Response;
import nhom11.nova.dto.category.CategoryCreateRequest;
import nhom11.nova.dto.category.CategoryResponse;
import nhom11.nova.dto.category.CategoryUpdateInfoRequest;
import nhom11.nova.dto.category.CategoryUpdateStatus;
import nhom11.nova.dto.category.ProductInCategoryResponse;
import nhom11.nova.enums.CategoryStatus;
import nhom11.nova.service.impl.CategoryServiceImpl;
import org.springframework.data.domain.Page;
import org.springframework.security.access.prepost.PreAuthorize;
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
    public Response<CategoryResponse> updateInfoCategory(@PathVariable("id") UUID id ,@Valid @RequestBody CategoryUpdateInfoRequest request) {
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

    @GetMapping
    public Response<Page<CategoryResponse>> getCategories(
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) CategoryStatus categoryStatus
            ) {
        return Response.success("Lấy danh sách danh mục thành công",
                categoryService.getCategories(search, page, size, categoryStatus));
    }

    @GetMapping("/{id}")
    public Response<CategoryResponse> getCategoryById(@PathVariable UUID id) {
        return Response.success("Lấy thông tin danh mục thành công", categoryService.getCategoryById(id));
    }

    @GetMapping("/{id}/products")
    public Response<List<ProductInCategoryResponse>> getProductsByCategory(@PathVariable UUID id) {
        return Response.success("Lấy danh sách sản phẩm theo danh mục thành công",
                categoryService.getProductsByCategory(id));
    }
}
