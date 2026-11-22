package nhom11.nova.dto;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import nhom11.nova.enums.PaymentMethod;
import nhom11.nova.util.OrderIdValidator;
import nhom11.nova.util.StrictStringDeserializer;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaymentCreateRequest {

    @NotBlank(message = "Mã đơn hàng (orderId) không được để trống")
    @Pattern(regexp = OrderIdValidator.REGEX, message = OrderIdValidator.MESSAGE)
    @JsonDeserialize(using = StrictStringDeserializer.class)
    private String orderId;

    @NotNull(message = "Phương thức thanh toán (paymentMethod) không được để trống")
    private PaymentMethod paymentMethod;
}
