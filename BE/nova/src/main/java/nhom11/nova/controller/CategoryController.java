package nhom11.nova.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import lombok.RequiredArgsConstructor;
import nhom11.nova.dto.auth.response.Responsed;
import nhom11.nova.dto.category.CategoryCreateRequest;
import nhom11.nova.dto.category.CategoryResponse;
import nhom11.nova.dto.category.CategoryUpdateInfoRequest;
import nhom11.nova.dto.category.CategoryUpdateStatus;
import nhom11.nova.dto.category.ProductInCategoryResponse;
import nhom11.nova.service.impl.CategoryServiceImpl;
import nhom11.nova.enums.CategoryStatus;

@RestController
@RequestMapping("/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryServiceImpl categoryService;

    @PreAuthorize("hasRole('MANAGER')")
    @PostMapping
    public ResponseEntity<Responsed<CategoryResponse>> createCategory(
            @RequestBody CategoryCreateRequest categoryCreateRequest) {
        Responsed<CategoryResponse> responsed = categoryService.createCategory(categoryCreateRequest);
        return ResponseEntity.status(responsed.getCode()).body(responsed);
    }

    @PreAuthorize("hasRole('MANAGER')")
    @PutMapping("/info")
    public ResponseEntity<Responsed<CategoryResponse>> updateInfoCategory(
            @RequestBody CategoryUpdateInfoRequest categoryUpdateInfoRequest) {
        Responsed<CategoryResponse> responsed = categoryService.updateInfoCategory(categoryUpdateInfoRequest);
        return ResponseEntity.status(responsed.getCode()).body(responsed);
    }

    @PreAuthorize("hasRole('MANAGER')")
    @PutMapping("/active")
    public ResponseEntity<Responsed<CategoryResponse>> activeCategory(
            @RequestBody UUID id) {
        Responsed<CategoryResponse> responsed = categoryService.updateStatusCategory(
                CategoryUpdateStatus.builder().cateId(id).status(CategoryStatus.ACTIVE).build());
        return ResponseEntity.status(responsed.getCode()).body(responsed);
    }

    @PreAuthorize("hasRole('MANAGER')")
    @PutMapping("/inactive")
    public ResponseEntity<Responsed<CategoryResponse>> inactiveCategory(
            @RequestBody UUID id) {
        Responsed<CategoryResponse> responsed = categoryService.updateStatusCategory(
                CategoryUpdateStatus.builder().cateId(id).status(CategoryStatus.INACTIVE).build());
        return ResponseEntity.status(responsed.getCode()).body(responsed);
    }

    @PreAuthorize("hasRole('MANAGER')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Responsed<Void>> removeCategoryById(
            @PathVariable UUID id) {
        Responsed<Void> responsed = categoryService.removeCategoryById(id);
        return ResponseEntity.status(responsed.getCode()).body(responsed);
    }

    @GetMapping
    public ResponseEntity<Responsed<Page<CategoryResponse>>> getCategories(
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Responsed<Page<CategoryResponse>> responsed = categoryService.getCategories(search, page, size);
        return ResponseEntity.status(responsed.getCode()).body(responsed);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Responsed<CategoryResponse>> getCategoryById(
            @PathVariable UUID id) {
        Responsed<CategoryResponse> responsed = categoryService.getCategoryById(id);
        return ResponseEntity.status(responsed.getCode()).body(responsed);
    }

    @GetMapping("/{id}/products")
    public ResponseEntity<Responsed<List<ProductInCategoryResponse>>> getProductsByCategory(
            @PathVariable UUID id) {
        Responsed<List<ProductInCategoryResponse>> responsed = categoryService.getProductsByCategory(id);
        return ResponseEntity.status(responsed.getCode()).body(responsed);
    }
}