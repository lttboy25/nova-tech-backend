package nhom11.nova.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ActualDeliveryUpdateRequest {

    @NotNull(message = "Ngày giao thực tế (actualDeliveryDate) không được để trống")
    private LocalDateTime actualDeliveryDate;
}
