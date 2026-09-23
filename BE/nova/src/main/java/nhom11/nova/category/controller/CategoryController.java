package nhom11.nova.category.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import lombok.RequiredArgsConstructor;
import nhom11.nova.auth.dto.response.Response;
import nhom11.nova.category.dto.CategoryCreateRequest;
import nhom11.nova.category.dto.CategoryResponse;
import nhom11.nova.category.dto.CategoryUpdateInfoRequest;
import nhom11.nova.category.dto.CategoryUpdateStatus;
import nhom11.nova.category.dto.ProductInCategoryResponse;
import nhom11.nova.category.service.CategoryService;
import nhom11.nova.enums.CategoryStatus;

@RestController
@RequestMapping("/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;

    @PreAuthorize("hasRole('MANAGER')")
    @PostMapping
    public ResponseEntity<Response<CategoryResponse>> createCategory(
            @RequestBody CategoryCreateRequest categoryCreateRequest) {
        Response<CategoryResponse> response = categoryService.createCategory(categoryCreateRequest);
        return ResponseEntity.status(response.getCode()).body(response);
    }

    @PreAuthorize("hasRole('MANAGER')")
    @PutMapping("/info")
    public ResponseEntity<Response<CategoryResponse>> updateInfoCategory(
            @RequestBody CategoryUpdateInfoRequest categoryUpdateInfoRequest) {
        Response<CategoryResponse> response = categoryService.updateInfoCategory(categoryUpdateInfoRequest);
        return ResponseEntity.status(response.getCode()).body(response);
    }

    @PreAuthorize("hasRole('MANAGER')")
    @PutMapping("/active")
    public ResponseEntity<Response<CategoryResponse>> activeCategory(
            @RequestBody UUID id) {
        Response<CategoryResponse> response = categoryService.updateStatusCategory(
                CategoryUpdateStatus.builder().cateId(id).status(CategoryStatus.ACTIVE).build());
        return ResponseEntity.status(response.getCode()).body(response);
    }

    @PreAuthorize("hasRole('MANAGER')")
    @PutMapping("/inactive")
    public ResponseEntity<Response<CategoryResponse>> inactiveCategory(
            @RequestBody UUID id) {
        Response<CategoryResponse> response = categoryService.updateStatusCategory(
                CategoryUpdateStatus.builder().cateId(id).status(CategoryStatus.INACTIVE).build());
        return ResponseEntity.status(response.getCode()).body(response);
    }

    @PreAuthorize("hasRole('MANAGER')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Response<Void>> removeCategoryById(
            @PathVariable UUID id) {
        Response<Void> response = categoryService.RemoveCategoryById(id);
        return ResponseEntity.status(response.getCode()).body(response);
    }

    @GetMapping
    public ResponseEntity<Response<Page<CategoryResponse>>> getCategories(
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Response<Page<CategoryResponse>> response = categoryService.getCategories(search, page, size);
        return ResponseEntity.status(response.getCode()).body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Response<CategoryResponse>> getCategoryById(
            @PathVariable UUID id) {
        Response<CategoryResponse> response = categoryService.getCategoryById(id);
        return ResponseEntity.status(response.getCode()).body(response);
    }

    @GetMapping("/{id}/products")
    public ResponseEntity<Response<List<ProductInCategoryResponse>>> getProductsByCategory(
            @PathVariable UUID id) {
        Response<List<ProductInCategoryResponse>> response = categoryService.getProductsByCategory(id);
        return ResponseEntity.status(response.getCode()).body(response);
    }
}