package nhom11.nova.exception.product;

import java.math.BigDecimal;

public class InvalidPriceRangeException extends RuntimeException {
  public InvalidPriceRangeException(BigDecimal minPrice, BigDecimal maxPrice) {
    super("Khoảng giá không hợp lệ: minPrice (" + minPrice + ") lớn hơn maxPrice (" + maxPrice + ")");
  }
}