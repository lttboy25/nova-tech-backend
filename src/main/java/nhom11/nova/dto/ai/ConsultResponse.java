package nhom11.nova.dto.ai;

import java.util.List;
import java.util.UUID;

/** cartAdded: các món AI vừa thêm vào giỏ trong lượt này (rỗng nếu không thêm gì). */
public record ConsultResponse(String answer, List<UUID> productIds, List<CartAddedItem> cartAdded) {

    public ConsultResponse(String answer, List<UUID> productIds) {
        this(answer, productIds, List.of());
    }
}
