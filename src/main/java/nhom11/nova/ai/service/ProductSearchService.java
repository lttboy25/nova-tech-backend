package nhom11.nova.ai.service;

import lombok.RequiredArgsConstructor;
import nhom11.nova.entity.Product;
import nhom11.nova.repository.ProductRepository;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductSearchService {
    private final VectorStore vectorStore;
    private final ProductRepository productRepository;

    public List<Product> search(String q, int topK) {
        String query = q == null ? "" : q.trim();
        if (query.length() < 2) return List.of();

        List<UUID> ids = vectorStore.similaritySearch(SearchRequest.builder()
                        .query(query).topK(topK).similarityThreshold(0.70)   // Atlas: score = (1+cos)/2, chỉnh theo dữ liệu thật
                        .filterExpression("status in ['ACTIVE','OUT_OF_STOCK']").build())
                .stream().map(d -> UUID.fromString(d.getId())).toList();

        if (!ids.isEmpty()) {
            Map<UUID, Product> byId = productRepository.findAllById(ids).stream()
                    .collect(Collectors.toMap(Product::getProductId, p -> p));
            List<Product> ordered = ids.stream().map(byId::get).filter(Objects::nonNull).toList();
            if (!ordered.isEmpty()) return ordered;          // giá, tồn kho lấy từ MySQL
        }
        // fallback: LIKE keyword sẵn có của bạn
        return productRepository.searchProducts(query, null, null, null, null, null, null,
                false, PageRequest.of(0, topK)).getContent();
    }
}
