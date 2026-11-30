package nhom11.nova.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import nhom11.nova.dto.auth.response.Response;
import nhom11.nova.dto.product.*;
import nhom11.nova.enums.ProductStatus;
import nhom11.nova.service.ProductService;
import org.springframework.data.domain.Page;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

/**
 * Lưu ý: nếu module khác cũng có controller với @RequestMapping("/products")
 * thì gộp vào một class, tránh hai @RestController cùng một đường dẫn gốc.
 */
@RestController
@RequestMapping("/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    // 1. Thêm sản phẩm
    @PreAuthorize("hasRole('MANAGER')")
    @PostMapping
    public Response<ProductResponse> createProduct(@Valid @RequestBody ProductRequest request) {
        return Response.success("Tạo sản phẩm thành công", productService.createProduct(request));
    }

    // 2. Sửa sản phẩm
    @PreAuthorize("hasRole('MANAGER')")
    @PutMapping("/{id}")
    public Response<ProductResponse> updateProduct(
            @PathVariable("id") UUID id,
            @Valid @RequestBody ProductUpdateRequest request) {
        return Response.success("Cập nhật sản phẩm thành công", productService.updateProduct(id, request));
    }

    // 3 + 4. Xóa mềm / ngừng bán
    @PreAuthorize("hasRole('MANAGER')")
    @DeleteMapping("/{productId}")
    public Response<Void> deleteProduct(@PathVariable("productId") UUID id) {
        productService.deleteProduct(id);
        return Response.success("Xóa sản phẩm thành công", null);
    }

    // 4. Kích hoạt lại
    @PreAuthorize("hasRole('MANAGER')")
    @PatchMapping("/{productId}/restore")
    public Response<Void> restoreProduct(@PathVariable("productId") UUID id) {
        productService.restoreProduct(id);
        return Response.success("Kích hoạt lại sản phẩm thành công", null);
    }

    // 5. Cập nhật tồn kho
    @PreAuthorize("hasRole('MANAGER')")
    @PatchMapping("/{productId}/stock")
    public Response<Void> adjustStock(
            @PathVariable("productId") UUID productId,
            @Valid @RequestBody StockAdjustmentRequest request) {
        productService.adjustStock(productId, request);
        return Response.success("Cập nhật tồn kho thành công", null);
    }

    // 6. Chi tiết sản phẩm
    // Bán chạy nhất (trang chủ). Đường dẫn cố định nên Spring ưu tiên hơn /{productId}.
    @GetMapping("/best-sellers")
    public Response<List<BestSellingProductResponse>> getBestSellers(
            @RequestParam(defaultValue = "30") int days,
            @RequestParam(defaultValue = "8") int limit,
            @RequestParam(required = false) UUID categoryId) {
        return Response.success("Lấy sản phẩm bán chạy thành công",
                productService.getBestSellers(days, limit, categoryId));
    }

    @GetMapping("/{productId}")
    public Response<ProductDetailResponse> getProductDetail(@PathVariable UUID productId) {
        return Response.success("Lấy chi tiết sản phẩm thành công", productService.getProductDetail(productId));
    }

    // 7, 8, 9, 10. Danh sách + tìm kiếm + lọc + hết hàng (outOfStock=true)
    @GetMapping
    public Response<Page<ProductSummaryResponse>> getProducts(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) UUID categoryId,
            @RequestParam(required = false) UUID brandId,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) ProductStatus status,
            @RequestParam(required = false) Boolean outOfStock,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir,
            @RequestParam(defaultValue = "false") boolean includeDeleted) {
        Page<ProductSummaryResponse> result = productService.getProducts(
                keyword, categoryId, brandId, minPrice, maxPrice, status, outOfStock,
                page, size, sortBy, sortDir, includeDeleted);
        return Response.success("Lấy danh sách sản phẩm thành công", result);
    }
}