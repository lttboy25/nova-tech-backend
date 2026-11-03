package nhom11.nova.dto.order;

import lombok.*;

import java.util.List;
import java.util.UUID;

/**
 * nova
 * Author: Phi Hoàng
 * Date: 12/09/2026
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class OrderCreateFromCartRequestDTO {
    private List<UUID> cartItemIds;
}
