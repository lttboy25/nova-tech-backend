package nhom11.nova.thieu.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InventoryStatisticsResponse {
    private UUID productId;
    private String name;
    private int stock;
    private String status; // OUT_OF_STOCK | LOW_STOCK
}
