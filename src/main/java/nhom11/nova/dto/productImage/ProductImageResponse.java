package nhom11.nova.dto.productImage;

import nhom11.nova.entity.ProductImage;

import java.util.UUID;

/** Ảnh sản phẩm trả về cho FE sau khi tải lên / đặt ảnh đại diện. */
public record ProductImageResponse(UUID imageId, String imageUrl, boolean isPrimary) {

    public static ProductImageResponse from(ProductImage image) {
        return new ProductImageResponse(
                image.getImageId(),
                image.getImageUrl(),
                Boolean.TRUE.equals(image.getIsPrimary()));
    }
}
