package nhom11.nova.ai.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import nhom11.nova.entity.Product;
import nhom11.nova.enums.ProductStatus;
import nhom11.nova.repository.ProductRepository;
import nhom11.nova.service.ProductService;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;
@Slf4j
@Service
@RequiredArgsConstructor
public class ProductSearchService {

    private final VectorStore vectorStore;
    private final ProductRepository productRepository;
    private final ProductService productService;

    public List<Product> search(String query, BigDecimal maxPrice) {
        try {
            List<Document> docs = vectorStore.similaritySearch(
                    SearchRequest.builder().query(query).topK(10).similarityThreshold(0.5).build());

            List<UUID> ids = docs.stream().map(d -> UUID.fromString(d.getId())).toList();
            return loadAndFilter(ids, maxPrice);

        } catch (Exception e) {
            log.warn("Vector search lỗi, chuyển sang tìm theo từ khóa: {}", e.getMessage());
            return keywordSearch(query, maxPrice);
        }
    }

    private List<Product> loadAndFilter(List<UUID> ids, BigDecimal maxPrice) {
        Map<UUID, Product> byId = productRepository.findAllById(ids).stream()
                .collect(Collectors.toMap(Product::getProductId, p -> p));

        return ids.stream()
                .map(byId::get)
                .filter(Objects::nonNull)
                .filter(p -> p.getStatus() == ProductStatus.ACTIVE && p.getStock() > 0)
                .filter(p -> maxPrice == null || p.getPrice().compareTo(maxPrice) <= 0)
                .limit(5)
                .toList();
    }
    private List<Product> keywordSearch(String query, BigDecimal maxPrice) {
        Set<UUID> ids = new LinkedHashSet<>();

        // thử từng từ có ít nhất 3 ký tự, vì cả câu dài thường không khớp tên sản phẩm
        for (String word : query.trim().split("\\s+")) {
            if (word.length() < 3) continue;
            productService.getProducts(
                            word, null, null, null, maxPrice, ProductStatus.ACTIVE, false,
                            0, 10, "createdAt", "desc", false)
                    .forEach(s -> ids.add(s.getProductId()));
        }
        return loadAndFilter(new ArrayList<>(ids), maxPrice);
    }
}