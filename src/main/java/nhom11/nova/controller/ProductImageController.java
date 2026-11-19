package nhom11.nova.controller;

import lombok.RequiredArgsConstructor;
import nhom11.nova.dto.auth.response.Response;
import nhom11.nova.dto.productImage.ProductImageResponse;
import nhom11.nova.service.ProductImageService;
import nhom11.nova.service.impl.ProductImageServiceImpl;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

/**
 * Ảnh sản phẩm (chỉ MANAGER).
 * Dùng đường dẫn gốc riêng /products/{productId}/images nên không trùng với ProductController.
 * Tên role "MANAGER": đối chiếu với claim "role" trong JWT của dự án.
 */
@RestController
@RequestMapping("/products/{productId}/images")
@RequiredArgsConstructor
@PreAuthorize("hasRole('MANAGER')")
public class ProductImageController {

    private final ProductImageService productImageService;
    private final ProductImageServiceImpl productImageServiceImpl;

    // 1. Tải ảnh lên (nhiều ảnh, phần "images")
    @PreAuthorize("hasRole('MANAGER')")
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Response<List<ProductImageResponse>> addImages(
            @PathVariable("productId") UUID productId,
            @RequestPart("images") List<MultipartFile> images) {
        return Response.success("Tải ảnh sản phẩm thành công", productImageServiceImpl.addImages(productId, images));
    }

    // 2. Đặt ảnh đại diện
    @PatchMapping("/{imageId}/primary")
    public Response<List<ProductImageResponse>> setPrimary(
            @PathVariable("productId") UUID productId,
            @PathVariable("imageId") UUID imageId) {
        return Response.success("Đặt ảnh đại diện thành công", productImageServiceImpl.setPrimary(productId, imageId));
    }

    // 3. Xóa ảnh
    @DeleteMapping("/{imageId}")
    public Response<Void> deleteImage(
            @PathVariable("productId") UUID productId,
            @PathVariable("imageId") UUID imageId) {
        productImageService.deleteImage(productId, imageId);
        return Response.success("Xóa ảnh sản phẩm thành công", null);
    }

    @GetMapping
    public Response<List<ProductImageResponse>> getImages(
            @PathVariable("productId") UUID productId) {
        return Response.success("Lấy ảnh sản phẩm thành công", productImageServiceImpl.getImages(productId));
    }

}