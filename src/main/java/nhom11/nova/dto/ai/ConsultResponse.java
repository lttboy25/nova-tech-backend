package nhom11.nova.dto.ai;

import java.util.List;
import java.util.UUID;

public record ConsultResponse(String answer, List<UUID> productIds) {}
