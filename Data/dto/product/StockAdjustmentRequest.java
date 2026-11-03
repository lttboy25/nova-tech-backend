/*
 * @ (#) StockAdjustmentRequest.java       1.0
 *
 * Copyright (c) 2026 IUH. All rights reserved
 */
package nhom11.nova.dto.product;


import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import nhom11.nova.enums.StockAjustmentType;

/*
 * @description:
 * @author: Duc Thuan
 * @date: 27/9/2026
 * @version:    1.0
 * @created:
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class StockAdjustmentRequest {
    @NotNull(message = "Loại điều chỉnh không được để trống")
    private StockAjustmentType type;

    @NotNull(message = "Số lượng không được để trống")
    @Min(value = 1, message = "Số lượng phải lớn hơn 0")
    private Integer quantity;
}
