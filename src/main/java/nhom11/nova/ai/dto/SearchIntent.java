package nhom11.nova.ai.dto;

import java.math.BigDecimal;

public record SearchIntent(String intentType, String searchText, BigDecimal maxPrice) {}