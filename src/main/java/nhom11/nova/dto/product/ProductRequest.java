package nhom11.nova.dto.product;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import jakarta.validation.Valid;
import nhom11.nova.dto.variant.VariantRequest;

import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * MODULE 6 — tạo sản phẩm mới, gán brand + category.
 */
public record ProductRequest(
        @NotBlank(message = "Tên sản phẩm không được để trống")
        @Size(max = 255, message = "Tên sản phẩm tối đa 255 ký tự")
        String name,

        @Size(max = 2000, message = "Mô tả tối đa 2000 ký tự")
        String description,

        @NotNull(message = "Giá không được để trống")
        @DecimalMin(value = "0.0", inclusive = false, message = "Giá phải lớn hơn 0")
        BigDecimal price,

        @NotNull(message = "Tồn kho không được để trống")
        @Min(value = 1, message = "Tồn kho khi tạo sản phẩm tối thiểu là 1")
        Integer stock,

        @NotNull(message = "brandId không được để trống")
        UUID brandId,

        @NotNull(message = "categoryId không được để trống")
        UUID categoryId,

        // Không bắt buộc: {"CPU": "Intel Core i5", "RAM": "16 GB"}
        Map<String, String> specifications,

        // Biến thể (màu, dung lượng...). null = giữ nguyên; [] = bỏ hết biến thể.
        // Có biến thể thì giá / tồn kho của sản phẩm được tính lại từ biến thể.
        @Valid
        List<VariantRequest> variants
) {}
