package nhom11.nova.ai.service;


import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import nhom11.nova.entity.Product;
import nhom11.nova.enums.ProductStatus;
import nhom11.nova.repository.ProductRepository;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProductIngestionService {

    private final ProductRepository productRepository;
    private final ProductEnrichmentService enrichment;
    private final VectorStore vectorStore;

    public int reindexAll() {
        int ok = 0;
        for (Product p : productRepository.findAll()) {
            if (p.getStatus() != ProductStatus.ACTIVE) continue;
            try {
                index(p);
                ok++;
                Thread.sleep(500); // tránh vượt rate limit của Gemini
            } catch (Exception e) {
                log.warn("Bỏ qua sản phẩm {}: {}", p.getProductId(), e.getMessage());
            }
        }
        return ok;
    }

    public void index(Product p) {
        String text = p.getName()
                + ". Loại: " + (p.getCategory() != null ? p.getCategory().getCategoryName() : "")
                + ". Thương hiệu: " + (p.getBrand() != null ? p.getBrand().getBrandName() : "")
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