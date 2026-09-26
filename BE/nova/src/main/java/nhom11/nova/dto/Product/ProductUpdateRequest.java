/*
 * @ (#) ProductUpdateRequest.java       1.0     4
 *
 * Copyright (c) 2026 IUH. All rights reserved
 */
package nhom11.nova.dto.Product;


import jakarta.validation.constraints.*;

import java.math.BigDecimal;

/*
 * @description:
 * @author: Duc Thuan
 * @date: 25/9/2026
 * @version:    1.0
 * @created:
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
        Integer stock
) {
}
