package nhom11.nova.dto.Brand;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * MODULE 1 (suy luận lại, chưa xác nhận với bản gốc) — đối chiếu kỹ trước khi dùng.
 * Dùng cho cả tạo mới (module 1) và cập nhật (module 2), vì cùng nhận
 * brandName + description, logo được truyền riêng dưới dạng MultipartFile.
 */
public record BrandRequest(
        @NotBlank(message = "Tên thương hiệu không được để trống")
        @Size(max = 255, message = "Tên thương hiệu tối đa 255 ký tự")
        String brandName,

        @Size(max = 2000, message = "Mô tả tối đa 2000 ký tự")
        String description
) {}
