package nhom11.nova.dto.ai;

import java.math.BigDecimal;

public record SearchIntent(String intentType, String searchText, BigDecimal maxPrice) {}