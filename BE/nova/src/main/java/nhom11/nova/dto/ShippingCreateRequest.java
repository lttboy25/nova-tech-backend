package nhom11.nova.dto;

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
    private String orderId;
    private String recipientName;
    private String recipientPhone;
    private String shippingAddress;
    private String shippingMethod; // STANDARD | EXPRESS
}
