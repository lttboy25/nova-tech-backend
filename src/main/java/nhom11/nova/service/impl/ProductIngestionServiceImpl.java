package nhom11.nova.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import nhom11.nova.entity.Product;
import nhom11.nova.entity.Review;
import nhom11.nova.enums.ProductStatus;
import nhom11.nova.repository.ProductRepository;
import nhom11.nova.repository.ReviewRepository;
import nhom11.nova.service.ProductEnrichmentService;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Predicate;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProductIngestionServiceImpl {

    private final ProductRepository productRepository;
    private final ProductEnrichmentService enrichment;

    private final VectorStore vectorStore;

    private final MongoTemplate mongoTemplate;
    private final AtomicBoolean running = new AtomicBoolean(false);

    @Value("${spring.ai.vectorstore.mongodb.collection-name:vector_store}")
    private String collectionName;

    // Admin gọi: nạp lại TOÀN BỘ
    public int reindexAll() {
        return run(p -> true);
    }

    // Lúc khởi động: chỉ nạp sản phẩm CHƯA có trong vector store
    public int indexMissing() {
        Set<String> existing = new HashSet<>();
        mongoTemplate.getCollection(collectionName)
                .distinct("_id", String.class)
                .into(existing);
        return run(p -> !existing.contains(p.getProductId().toString()));
    }

    private int run(Predicate<Product> filter) {
        // tránh chạy trùng nếu admin bấm reindex lúc server đang tự nạp
        if (!running.compareAndSet(false, true)) {
            log.warn("Đang có tiến trình nạp khác, bỏ qua");
            return 0;
        }
        try {
            List<Product> toIndex = productRepository.findAll().stream()
                    .filter(p -> p.getStatus() == ProductStatus.ACTIVE && filter.test(p))
                    .toList();
            log.info("Cần nạp {} sản phẩm", toIndex.size());

            int ok = 0;
            for (Product p : toIndex) {
                if (p.getStatus() != ProductStatus.ACTIVE || !filter.test(p)) continue;
                try {
                    index(p);
                    ok++;
                    Thread.sleep(500); // tránh rate limit Gemini
                } catch (Exception e) {
                    log.warn("Bỏ qua sản phẩm {}: {}", p.getProductId(), e.getMessage());
                }
            }
            return ok;
        } finally {
            running.set(false);
        }
    }

    public void index(Product p) {
        String text = p.getName()
                + ". Loại: " + (p.getCategory() != null ? p.getCategory().getCategoryName() : "")
                + ". Thương hiệu: " + (p.getBrand() != null ? p.getBrand().getBrandName() : "")
                + ". Thông số kỹ thuật: " + (p.getSpecifications() != null ? p.getSpecifications() : "")
                + ". Giá: " + (p.getPrice() != null ? p.getPrice().toString() : "")
                + ". " + Objects.toString(p.getDescription(), "")
                + ". " + enrichment.enrich(p);

        String id = p.getProductId().toString();
        vectorStore.delete(List.of(id));            // nạp lại thì ghi đè, không bị trùng
        vectorStore.add(List.of(new Document(id, text, Map.of("productId", id))));
    }

    public void remove(UUID productId) {
        vectorStore.delete(List.of(productId.toString()));
    }
}