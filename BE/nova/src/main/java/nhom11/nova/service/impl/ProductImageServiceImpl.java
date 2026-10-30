package nhom11.nova.service.impl;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import nhom11.nova.dto.product.ProductImageResponse;
import nhom11.nova.entity.Product;
import nhom11.nova.entity.ProductImage;
import nhom11.nova.enums.ProductStatus;
import nhom11.nova.exception.AppException;
import nhom11.nova.exception.ErrorCode;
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

@Slf4j
@Service
@RequiredArgsConstructor
public class ProductImageServiceImpl implements ProductImageService {

    private static final int MAX_IMAGES_PER_PRODUCT = 5;
    private static final Set<String> ALLOWED_CONTENT_TYPES = Set.of("image/jpeg", "image/png", "image/webp");
    private static final long MAX_FILE_SIZE = 5L * 1024 * 1024; // 5MB

    private final ProductRepository productRepository;
    private final ProductImageRepository productImageRepository;
    private final Cloudinary cloudinary;

    @Override
    @Transactional
    public ProductImageResponse uploadImage(UUID productId, MultipartFile file, boolean isPrimary) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new AppException(ErrorCode.PRODUCT_NOT_FOUND));

        if (product.getStatus() == ProductStatus.INACTIVE) {
            throw new AppException(ErrorCode.PRODUCT_DELETED);
        }

        validateFile(file);

        long currentCount = productImageRepository.countByProduct_ProductId(productId);
        if (currentCount >= MAX_IMAGES_PER_PRODUCT) {
            throw new AppException(ErrorCode.MAX_IMAGE_COUNT_EXCEEDED,
                    "Mỗi sản phẩm tối đa " + MAX_IMAGES_PER_PRODUCT + " ảnh");
        }

        Map<?, ?> uploadResult;
        try {
            uploadResult = cloudinary.uploader().upload(file.getBytes(),
                    ObjectUtils.asMap("folder", "products/" + productId));
        } catch (IOException ex) {
            // Chi tiết lỗi chỉ ghi log, không trả cho client
            log.error("Upload ảnh sản phẩm {} thất bại: {}", productId, ex.getMessage(), ex);
            throw new AppException(ErrorCode.IMAGE_UPLOAD_FAILED);
        }

        String imageUrl = (String) uploadResult.get("secure_url");
        String publicId = (String) uploadResult.get("public_id");

        // Chỉ 1 ảnh primary/sản phẩm; ảnh đầu tiên tự động là primary
        boolean shouldBePrimary = isPrimary || currentCount == 0;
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

        return toResponse(productImageRepository.save(image));
    }

    @Override
    @Transactional
    public void deleteImage(UUID productId, UUID imageId) {
        ensureProductExists(productId);
        ProductImage image = findImageOfProduct(productId, imageId);

        try {
            cloudinary.uploader().destroy(image.getPublicId(), ObjectUtils.emptyMap());
        } catch (IOException ex) {
            // Lỗi dọn Cloudinary chỉ ghi log, không làm hỏng request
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
        ensureProductExists(productId);
        ProductImage image = findImageOfProduct(productId, imageId);

        if (Boolean.TRUE.equals(image.getIsPrimary())) {
            return; // đã là primary rồi, idempotent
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
        ensureProductExists(productId);

        return productImageRepository.findByProduct_ProductIdOrderByIsPrimaryDesc(productId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new AppException(ErrorCode.INVALID_IMAGE_FILE, "File ảnh không được để trống");
        }
        // Set.of(...).contains(null) ném NullPointerException, nên phải kiểm tra null trước
        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_CONTENT_TYPES.contains(contentType)) {
            throw new AppException(ErrorCode.INVALID_IMAGE_FILE);
        }
        if (file.getSize() > MAX_FILE_SIZE) {
            throw new AppException(ErrorCode.IMAGE_TOO_LARGE);
        }
    }

    private void ensureProductExists(UUID productId) {
        if (!productRepository.existsById(productId)) {
            throw new AppException(ErrorCode.PRODUCT_NOT_FOUND);
        }
    }

    private ProductImage findImageOfProduct(UUID productId, UUID imageId) {
        return productImageRepository.findById(imageId)
                .filter(img -> img.getProduct().getProductId().equals(productId))
                .orElseThrow(() -> new AppException(ErrorCode.IMAGE_NOT_FOUND));
    }

    private ProductImageResponse toResponse(ProductImage img) {
        return ProductImageResponse.builder()
                .imageId(img.getImageId())
                .imageUrl(img.getImageUrl())
                .publicId(img.getPublicId())
                .isPrimary(img.getIsPrimary())
                .build();
    }
}