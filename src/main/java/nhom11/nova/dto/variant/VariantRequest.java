package nhom11.nova.dto.variant;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;

/**
 * Một dòng biến thể trong form sản phẩm của Manager.
 * variantId = null -> tạo mới; có variantId -> sửa biến thể đó.
 */
public record VariantRequest(
        UUID variantId,

        @Size(max = 150, message = "Tên biến thể tối đa 150 ký tự")
        String name,

        // {"Màu sắc": "Đen", "Dung lượng": "32GB"}; có thể bỏ trống nếu chỉ dùng tên
        Map<String, String> options,

        @Size(max = 64, message = "SKU tối đa 64 ký tự")
        String sku,

        @NotNull(message = "Vui lòng nhập giá cho biến thể")
        @DecimalMin(value = "0.0", inclusive = false, message = "Giá biến thể phải lớn hơn 0")
        BigDecimal price,

        @NotNull(message = "Vui lòng nhập tồn kho cho biến thể")
        @PositiveOrZero(message = "Tồn kho biến thể phải >= 0")
        Integer stock,

        @Size(max = 500, message = "Đường dẫn ảnh quá dài")
        String imageUrl,

        Boolean active
) {}
