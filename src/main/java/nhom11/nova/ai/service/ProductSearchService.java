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

    public List<Product> search(String query, BigDecimal maxPrice) {
        List<Document> docs = vectorStore.similaritySearch(
                SearchRequest.builder().query(query).topK(10).similarityThreshold(0.45).build());

        docs.forEach(d -> log.info("score={} id={}", d.getScore(), d.getId()));

        List<UUID> ids = docs.stream().map(d -> UUID.fromString(d.getId())).toList();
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
}