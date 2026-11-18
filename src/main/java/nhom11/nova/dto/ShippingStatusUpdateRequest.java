package nhom11.nova.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import nhom11.nova.enums.ShippingStatus;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ShippingStatusUpdateRequest {

    @NotNull(message = "Trạng thái giao hàng (status) không được để trống")
    private ShippingStatus status;
}
