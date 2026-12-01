package nhom11.nova.dto.product;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import jakarta.validation.Valid;
import nhom11.nova.dto.variant.VariantRequest;

import java.util.List;
import java.util.Map;

/**
 * MODULE 9 — sửa sản phẩm: chỉ 4 trường name/description/price/stock.
 * Không đổi brandId/categoryId.
 */
public record ProductUpdateRequest(
        @NotBlank(message = "Tên sản phẩm không được để trống")
        @Size(max = 255, message = "Tên sản phẩm tối đa 255 ký tự")
        String name,

        @Size(max = 2000, message = "Mô tả tối đa 2000 ký tự")
        String description,

        @NotNull(message = "Giá không được để trống")
        @DecimalMin(value = "0.0", inclusive = false, message = "Giá phải lớn hơn 0")
        BigDecimal price,

        @NotNull(message = "Tồn kho không được để trống")
        @PositiveOrZero(message = "Tồn kho phải >= 0")
        Integer stock,

        // null = giữ nguyên thông số cũ; {} = xóa hết thông số
        Map<String, String> specifications,

        // Biến thể (màu, dung lượng...). null = giữ nguyên; [] = bỏ hết biến thể.
        // Có biến thể thì giá / tồn kho của sản phẩm được tính lại từ biến thể.
        @Valid
        List<VariantRequest> variants
) {}
