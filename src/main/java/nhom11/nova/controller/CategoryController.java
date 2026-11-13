package nhom11.nova.controller;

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
    public Response<CategoryResponse> createCategory(@RequestBody CategoryCreateRequest request) {
        return Response.success("Tạo danh mục thành công", categoryService.createCategory(request));
    }

    @PreAuthorize("hasRole('MANAGER')")
    @PutMapping("/info")
    public Response<CategoryResponse> updateInfoCategory(@RequestBody CategoryUpdateInfoRequest request) {
        return Response.success("Cập nhật danh mục thành công", categoryService.updateInfoCategory(request));
    }

    @PreAuthorize("hasRole('MANAGER')")
    @PutMapping("/active")
    public Response<CategoryResponse> activeCategory(@RequestBody UUID id) {
        CategoryResponse result = categoryService.updateStatusCategory(
                CategoryUpdateStatus.builder().cateId(id).status(CategoryStatus.ACTIVE).build());
        return Response.success("Kích hoạt danh mục thành công", result);
    }

    @PreAuthorize("hasRole('MANAGER')")
    @PutMapping("/inactive")
    public Response<CategoryResponse> inactiveCategory(@RequestBody UUID id) {
        CategoryResponse result = categoryService.updateStatusCategory(
                CategoryUpdateStatus.builder().cateId(id).status(CategoryStatus.INACTIVE).build());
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
            @RequestParam(defaultValue = "10") int size) {
        return Response.success("Lấy danh sách danh mục thành công",
                categoryService.getCategories(search, page, size));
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
