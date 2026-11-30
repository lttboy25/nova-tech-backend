package nhom11.nova.service;

import nhom11.nova.entity.Product;

import java.math.BigDecimal;
import java.util.List;

public interface ProductSearchService {
    List<Product> search(String query, BigDecimal maxPrice);
}
