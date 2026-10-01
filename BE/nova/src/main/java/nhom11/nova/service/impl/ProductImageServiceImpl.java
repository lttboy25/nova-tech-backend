/*
 * @ (#) ProductImageServiceImpl.java       1.0
 *
 * Copyright (c) 2026 IUH. All rights reserved
 */
package nhom11.nova.service.impl;


import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import nhom11.nova.dto.product.ProductImageResponse;
import nhom11.nova.entity.Product;
import nhom11.nova.entity.ProductImage;
import nhom11.nova.enums.ProductStatus;
import nhom11.nova.exception.product.ProductDeletedException;
import nhom11.nova.exception.product.ProductNotFoundException;
import nhom11.nova.exception.productImage.ImageUploadFailedException;
import nhom11.nova.exception.productImage.MaxImageCountExceededException;
import nhom11.nova.exception.productImage.ProductImageNotFoundException;
import nhom11.nova.repository.ProductImageRepository;
import nhom11.nova.repository.ProductRepository;
import nhom11.nova.service.ProductImageService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/*
 * @description:
 * @author: Duc Thuan
 * @date: 27/9/2026
 * @version:    1.0
 * @created:
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ProductImageServiceImpl implements ProductImageService {

    private static final int MAX_IMAGES_PER_PRODUCT = 5;
    private static final Set<String> ALLOWED_CONTENT_TYPES = Set.of("image/jpeg", "image/png", "image/webp");
    private static final long MAX_FILE_SIZE = 5 * 1024 * 1024; // 5MB

    private final ProductRepository productRepository;
    private final ProductImageRepository productImageRepository;
    private final Cloudinary cloudinary;

    @Override
    @Transactional
    public ProductImageResponse uploadImage(UUID productId, MultipartFile file, boolean isPrimary) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ProductNotFoundException(productId));

        if (product.getStatus() == ProductStatus.INACTIVE) {
            throw new ProductDeletedException(productId);
        }

        validateFile(file);

        long currentCount = productImageRepository.countByProduct_ProductId(productId);
        if (currentCount >= MAX_IMAGES_PER_PRODUCT) {
            throw new MaxImageCountExceededException(productId, MAX_IMAGES_PER_PRODUCT);
        }

        Map<?, ?> uploadResult;
        try {
            uploadResult = cloudinary.uploader().upload(file.getBytes(),
                    ObjectUtils.asMap("folder", "products/" + productId));
        } catch (IOException ex) {
            throw new ImageUploadFailedException(productId, ex.getMessage());
        }

        String imageUrl = (String) uploadResult.get("secure_url");
        String publicId = (String) uploadResult.get("public_id");

        // Nếu ảnh mới được đặt làm primary, bỏ cờ primary của ảnh cũ (chỉ 1 ảnh primary/sản phẩm)
        boolean shouldBePrimary = isPrimary || currentCount == 0; // ảnh đầu tiên tự động là primary
        if (shouldBePrimary) {
            productImageRepository.findByProduct_ProductIdAndIsPrimaryTrue(productId)
                    .ifPresent(old -> {
                        old.setIsPrimary(false);
                        productImageRepository.save(old);
                    });
        }

        ProductImage image = ProductImage.builder()
                .imageUrl(imageUrl)
                .publicId(publicId)
                .isPrimary(shouldBePrimary)
                .product(product)
                .build();

        ProductImage saved = productImageRepository.save(image);

        return ProductImageResponse.builder()
                .imageId(saved.getImageId())
                .imageUrl(saved.getImageUrl())
                .publicId(saved.getPublicId())
                .isPrimary(saved.getIsPrimary())
                .build();
    }

    private void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("File ảnh không được để trống");
        }
        if (!ALLOWED_CONTENT_TYPES.contains(file.getContentType())) {
            throw new IllegalArgumentException("Chỉ chấp nhận ảnh JPEG, PNG, WEBP");
        }
        if (file.getSize() > MAX_FILE_SIZE) {
            throw new IllegalArgumentException("Ảnh vượt quá dung lượng cho phép (5MB)");
        }
    }

    @Override
    @Transactional
    public void deleteImage(UUID productId, UUID imageId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ProductNotFoundException(productId));

        ProductImage image = productImageRepository.findById(imageId)
                .filter(img -> img.getProduct().getProductId().equals(productId))
                .orElseThrow(() -> new ProductImageNotFoundException(productId, imageId));

        try {
            cloudinary.uploader().destroy(image.getPublicId(), ObjectUtils.emptyMap());
        } catch (IOException ex) {
            log.warn("Xóa ảnh trên Cloudinary thất bại cho publicId={}: {}", image.getPublicId(), ex.getMessage());
        }

        boolean wasPrimary = Boolean.TRUE.equals(image.getIsPrimary());
        productImageRepository.delete(image);

        if (wasPrimary) {
            productImageRepository.findFirstByProduct_ProductId(productId)
                    .ifPresent(next -> {
                        next.setIsPrimary(true);
                        productImageRepository.save(next);
                    });
        }
    }

    @Override
    @Transactional
    public void setPrimaryImage(UUID productId, UUID imageId) {
        productRepository.findById(productId)
                .orElseThrow(() -> new ProductNotFoundException(productId));

        ProductImage image = productImageRepository.findById(imageId)
                .filter(img -> img.getProduct().getProductId().equals(productId))
                .orElseThrow(() -> new ProductImageNotFoundException(productId, imageId));

        if (Boolean.TRUE.equals(image.getIsPrimary())) {
            return; // đã là primary rồi, idempotent, không cần làm gì thêm
        }

        productImageRepository.findByProduct_ProductIdAndIsPrimaryTrue(productId)
                .ifPresent(old -> {
                    old.setIsPrimary(false);
                    productImageRepository.save(old);
                });

        image.setPrimary();
        productImageRepository.save(image);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductImageResponse> getImagesByProduct(UUID productId) {
        productRepository.findById(productId)
                .orElseThrow(() -> new ProductNotFoundException(productId));

        return productImageRepository.findByProduct_ProductIdOrderByIsPrimaryDesc(productId)
                .stream()
                .map(img -> ProductImageResponse.builder()
                        .imageId(img.getImageId())
                        .imageUrl(img.getImageUrl())
                        .publicId(img.getPublicId())
                        .isPrimary(img.getIsPrimary())
                        .build())
                .toList();
    }
}
