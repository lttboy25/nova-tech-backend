package nhom11.nova.dto;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import nhom11.nova.util.OrderIdValidator;
import nhom11.nova.util.StrictStringDeserializer;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ShippingCreateRequest {

    @NotBlank(message = "Mã đơn hàng (orderId) không được để trống")
    @Pattern(regexp = OrderIdValidator.REGEX, message = OrderIdValidator.MESSAGE)
    @JsonDeserialize(using = StrictStringDeserializer.class)
    private String orderId;

    @NotBlank(message = "Tên người nhận không được để trống")
    @Size(max = 100, message = "Tên người nhận tối đa 100 ký tự")
    @JsonDeserialize(using = StrictStringDeserializer.class)
    private String recipientName;

    @NotBlank(message = "Số điện thoại người nhận không được để trống")
    @Pattern(regexp = "^(0|\\+84)\\d{9}$", message = "Số điện thoại người nhận không hợp lệ (10 số, bắt đầu bằng 0 hoặc +84)")
    @JsonDeserialize(using = StrictStringDeserializer.class)
    private String recipientPhone;

    @NotBlank(message = "Địa chỉ giao hàng không được để trống")
    @Size(max = 255, message = "Địa chỉ giao hàng tối đa 255 ký tự")
    @JsonDeserialize(using = StrictStringDeserializer.class)
    private String shippingAddress;

    @NotBlank(message = "Phương thức vận chuyển không được để trống")
    @Pattern(regexp = ShippingFeeRequest.METHOD_REGEX, message = ShippingFeeRequest.METHOD_MESSAGE)
    @JsonDeserialize(using = StrictStringDeserializer.class)
    private String shippingMethod; // STANDARD | EXPRESS
}
