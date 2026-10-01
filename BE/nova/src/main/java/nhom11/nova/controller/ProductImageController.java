/*
 * @ (#) ProductImageController.java       1.0
 *
 * Copyright (c) 2026 IUH. All rights reserved
 */
package nhom11.nova.controller;


import lombok.RequiredArgsConstructor;
import nhom11.nova.dto.product.ProductImageResponse;
import nhom11.nova.service.ProductImageService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

/*
 * @description:
 * @author: Duc Thuan
 * @date: 27/9/2026
 * @version:    1.0
 * @created:
 */
@RestController
@RequestMapping("/api/products/{productId}/images")
@RequiredArgsConstructor
public class ProductImageController {

    private final ProductImageService productImageService;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ProductImageResponse> uploadImage(
            @PathVariable UUID productId,
            @RequestPart("file") MultipartFile file,
            @RequestParam(defaultValue = "false") boolean isPrimary) {
        ProductImageResponse response = productImageService.uploadImage(productId, file, isPrimary);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @DeleteMapping("/{imageId}")
    public ResponseEntity<Void> deleteImage(
            @PathVariable UUID productId,
            @PathVariable UUID imageId) {
        productImageService.deleteImage(productId, imageId);
        return ResponseEntity.noContent().build(); // 204
    }

    @PatchMapping("/{imageId}/primary")
    public ResponseEntity<Void> setPrimaryImage(
            @PathVariable UUID productId,
            @PathVariable UUID imageId) {
        productImageService.setPrimaryImage(productId, imageId);
        return ResponseEntity.noContent().build(); // 204
    }

    @GetMapping
    public ResponseEntity<List<ProductImageResponse>> getImagesByProduct(@PathVariable UUID productId) {
        return ResponseEntity.ok(productImageService.getImagesByProduct(productId));
    }
}
