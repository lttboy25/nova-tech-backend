/*
 * @ (#) ProductImageService.java       1.0
 *
 * Copyright (c) 2026 IUH. All rights reserved
 */

package nhom11.nova.service;

/*
 * @description:
 * @author: Duc Thuan
 * @date: 27/9/2026
 * @version:    1.0
 * @created:
 */

import nhom11.nova.dto.productImage.ProductImageResponse;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

public interface ProductImageService {
    ProductImageResponse uploadImage(UUID productId, MultipartFile file, boolean isPrimary);
    void deleteImage(UUID productId, UUID imageId);
    List<ProductImageResponse> setPrimary(UUID productId, UUID imageId);
    List<ProductImageResponse> getImagesByProduct(UUID productId);
    List<ProductImageResponse> addImages(UUID productId, List<MultipartFile> files);
    List<ProductImageResponse> getImages(UUID productId);
}
