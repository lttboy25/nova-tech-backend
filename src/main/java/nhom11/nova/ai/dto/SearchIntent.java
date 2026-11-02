package nhom11.nova.ai.dto;

import java.math.BigDecimal;

public record SearchIntent(String searchText, BigDecimal maxPrice) {}