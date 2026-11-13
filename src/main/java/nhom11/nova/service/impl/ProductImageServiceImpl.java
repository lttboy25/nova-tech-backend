package nhom11.nova.service.impl;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import nhom11.nova.dto.productImage.ProductImageResponse;
import nhom11.nova.entity.Product;
import nhom11.nova.entity.ProductImage;
import nhom11.nova.exception.AppException;
import nhom11.nova.exception.ErrorCode;
import nhom11.nova.repository.ProductRepository;
import nhom11.nova.service.ProductImageService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProductImageServiceImpl implements ProductImageService {

    private static final String FOLDER = "nova/products";
    private static final int MAX_IMAGES_PER_PRODUCT = 10;
    private static final long MAX_FILE_SIZE = 5L * 1024 * 1024; // 5MB
    private static final Set<String> ALLOWED_TYPES = Set.of("image/png", "image/jpeg", "image/webp");

    private final ProductRepository productRepository;
    private final Cloudinary cloudinary;

    @Override
    @Transactional
    public List<ProductImageResponse> addImages(UUID productId, List<MultipartFile> files) {
        Product product = findProduct(productId);

        List<MultipartFile> valid = files == null
                ? List.of()
                : files.stream().filter(f -> f != null && !f.isEmpty()).toList();
        if (valid.isEmpty()) {
            throw new AppException(ErrorCode.INVALID_KEY, "Chưa chọn ảnh nào");
        }
        if (product.getImages().size() + valid.size() > MAX_IMAGES_PER_PRODUCT) {
            throw new AppException(ErrorCode.INVALID_KEY,
                    "Mỗi sản phẩm tối đa " + MAX_IMAGES_PER_PRODUCT + " ảnh");
        }
        valid.forEach(this::validate);

        boolean hasPrimary = product.getImages().stream()
                .anyMatch(i -> Boolean.TRUE.equals(i.getIsPrimary()));

        List<ProductImage> added = new ArrayList<>();
        List<String> uploadedIds = new ArrayList<>();
        try {
            for (MultipartFile file : valid) {
                Map<?, ?> result = cloudinary.uploader().upload(
                        file.getBytes(),
                        ObjectUtils.asMap("folder", FOLDER, "resource_type", "image"));
                String publicId = (String) result.get("public_id");
                uploadedIds.add(publicId);

                added.add(ProductImage.builder()
                        .imageUrl((String) result.get("secure_url"))
                        .publicId(publicId)
                        .isPrimary(!hasPrimary && added.isEmpty())
                        .product(product)
                        .build());
            }
        } catch (IOException e) {
            uploadedIds.forEach(this::destroyQuietly);
            log.error("Lỗi khi tải ảnh sản phẩm {}: {}", productId, e.getMessage(), e);
            throw new AppException(ErrorCode.IMAGE_UPLOAD_FAILED, "Không thể tải ảnh sản phẩm lên");
        }

        product.getImages().addAll(added);
        productRepository.saveAndFlush(product);
        return added.stream().map(ProductImageResponse::from).toList();
    }

    @Override
    @Transactional
    public ProductImageResponse uploadImage(UUID productId, MultipartFile file, boolean isPrimary) {
        Product product = findProduct(productId);
        if (file == null || file.isEmpty()) {
            throw new AppException(ErrorCode.INVALID_KEY, "File ảnh trống");
        }
        validate(file);

        try {
            Map<?, ?> result = cloudinary.uploader().upload(
                    file.getBytes(),
                    ObjectUtils.asMap("folder", FOLDER, "resource_type", "image"));
            String publicId = (String) result.get("public_id");

            boolean hasPrimary = product.getImages().stream()
                    .anyMatch(i -> Boolean.TRUE.equals(i.getIsPrimary()));

            if (isPrimary) {
                product.getImages().forEach(i -> i.setIsPrimary(false));
            }

            ProductImage image = ProductImage.builder()
                    .imageUrl((String) result.get("secure_url"))
                    .publicId(publicId)
                    .isPrimary(isPrimary || !hasPrimary)
                    .product(product)
                    .build();

            product.getImages().add(image);
            productRepository.saveAndFlush(image.getProduct());

            return ProductImageResponse.from(image);
        } catch (IOException e) {
            log.error("Lỗi upload ảnh đơn: {}", e.getMessage(), e);
            throw new AppException(ErrorCode.IMAGE_UPLOAD_FAILED, "Không thể tải ảnh lên");
        }
    }

    @Override
    @Transactional
    public void deleteImage(UUID productId, UUID imageId) {
        Product product = findProduct(productId);
        ProductImage target = findImage(product, imageId);
        boolean wasPrimary = Boolean.TRUE.equals(target.getIsPrimary());

        product.getImages().remove(target);
        if (wasPrimary && !product.getImages().isEmpty()) {
            product.getImages().get(0).setPrimary();
        }
        productRepository.saveAndFlush(product);
        destroyQuietly(target.getPublicId());
    }

    @Override
    @Transactional
    public List<ProductImageResponse> setPrimary(UUID productId, UUID imageId) {
        Product product = findProduct(productId);
        ProductImage target = findImage(product, imageId);

        product.getImages().forEach(i -> i.setIsPrimary(false));
        target.setPrimary();
        productRepository.saveAndFlush(product);
        return product.getImages().stream().map(ProductImageResponse::from).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductImageResponse> getImages(UUID productId) {
        return findProduct(productId).getImages().stream().map(ProductImageResponse::from).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductImageResponse> getImagesByProduct(UUID productId) {
        return getImages(productId); // Tái sử dụng hoặc gọi trực tiếp
    }

    /* ---------------- helpers ---------------- */

    private Product findProduct(UUID productId) {
        return productRepository.findById(productId)
                .orElseThrow(() -> new AppException(ErrorCode.INVALID_KEY, "Không tìm thấy sản phẩm"));
    }

    private ProductImage findImage(Product product, UUID imageId) {
        return product.getImages().stream()
                .filter(i -> i.getImageId().equals(imageId))
                .findFirst()
                .orElseThrow(() -> new AppException(ErrorCode.INVALID_KEY, "Không tìm thấy ảnh của sản phẩm"));
    }

    private void validate(MultipartFile file) {
        if (file.getContentType() == null || !ALLOWED_TYPES.contains(file.getContentType())) {
            throw new AppException(ErrorCode.INVALID_KEY, "Chỉ nhận ảnh PNG, JPG hoặc WEBP");
        }
        if (file.getSize() > MAX_FILE_SIZE) {
            throw new AppException(ErrorCode.INVALID_KEY, "Mỗi ảnh tối đa 5MB");
        }
    }

    private void destroyQuietly(String publicId) {
        if (publicId == null || publicId.isBlank()) return;
        try {
            cloudinary.uploader().destroy(publicId, ObjectUtils.emptyMap());
        } catch (Exception e) {
            log.warn("Không thể xóa ảnh {} trên Cloudinary: {}", publicId, e.getMessage());
        }
    }
}