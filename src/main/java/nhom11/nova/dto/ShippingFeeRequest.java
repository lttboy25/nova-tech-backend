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
import nhom11.nova.util.StrictStringDeserializer;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ShippingFeeRequest {

    public static final String METHOD_REGEX = "^(?i)(STANDARD|EXPRESS)$";
    public static final String METHOD_MESSAGE = "Phương thức vận chuyển chỉ nhận STANDARD hoặc EXPRESS";

    @NotBlank(message = "Địa chỉ giao hàng không được để trống")
    @Size(max = 255, message = "Địa chỉ giao hàng tối đa 255 ký tự")
    @JsonDeserialize(using = StrictStringDeserializer.class)
    private String shippingAddress;

    @NotBlank(message = "Phương thức vận chuyển không được để trống")
    @Pattern(regexp = METHOD_REGEX, message = METHOD_MESSAGE)
    @JsonDeserialize(using = StrictStringDeserializer.class)
    private String shippingMethod; // STANDARD | EXPRESS
}
