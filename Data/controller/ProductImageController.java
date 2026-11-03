package nhom11.nova.controller;

import lombok.RequiredArgsConstructor;
import nhom11.nova.dto.auth.response.Response;
import nhom11.nova.dto.product.ProductImageResponse;
import nhom11.nova.service.ProductImageService;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/products/{productId}/images")
@RequiredArgsConstructor
public class ProductImageController {

    private final ProductImageService productImageService;

    // 11. Upload ảnh
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Response<ProductImageResponse> uploadImage(
            @PathVariable UUID productId,
            @RequestPart("file") MultipartFile file,
            @RequestParam(defaultValue = "false") boolean isPrimary) {
        return Response.success("Tải ảnh sản phẩm thành công",
                productImageService.uploadImage(productId, file, isPrimary));
    }

    // 12. Xóa ảnh
    @DeleteMapping("/{imageId}")
    public Response<Void> deleteImage(
            @PathVariable UUID productId,
            @PathVariable UUID imageId) {
        productImageService.deleteImage(productId, imageId);
        return Response.success("Xóa ảnh sản phẩm thành công", null);
    }

    // 13. Đặt ảnh đại diện
    @PatchMapping("/{imageId}/primary")
    public Response<Void> setPrimaryImage(
            @PathVariable UUID productId,
            @PathVariable UUID imageId) {
        productImageService.setPrimaryImage(productId, imageId);
        return Response.success("Đặt ảnh đại diện thành công", null);
    }

    // 14. Xem tất cả ảnh
    @GetMapping
    public Response<List<ProductImageResponse>> getImagesByProduct(@PathVariable UUID productId) {
        return Response.success("Lấy danh sách ảnh sản phẩm thành công",
                productImageService.getImagesByProduct(productId));
    }
}