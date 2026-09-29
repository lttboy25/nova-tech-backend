package nhom11.nova.thieu.dto.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ShippingCreateRequest {
    private Integer orderId;
    private String recipientName;
    private String recipientPhone;
    private String shippingAddress;
    private String shippingMethod; // STANDARD | EXPRESS
}
