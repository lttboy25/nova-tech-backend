package nhom11.nova.ai.service;

import com.google.common.collect.Lists;
import lombok.RequiredArgsConstructor;
import nhom11.nova.entity.Product;
import nhom11.nova.enums.ProductStatus;
import nhom11.nova.repository.ProductRepository;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProductVectorService {
    private final VectorStore vectorStore;
    private final ProductRepository productRepository;

    public void syncProduct(Product p) {
        if (p.getStatus() == ProductStatus.INACTIVE) { evictProduct(p.getProductId()); return; }
        vectorStore.add(List.of(toDocument(p)));        // cùng id nên ghi đè, không nhân bản
    }
    public void evictProduct(UUID productId) { vectorStore.delete(List.of(productId.toString())); }

    @Transactional(readOnly = true)
    public int reindexAll() {
        List<Document> docs = productRepository.findAll().stream()
                .filter(p -> p.getStatus() != ProductStatus.INACTIVE).map(this::toDocument).toList();
        Lists.partition(docs, 50).forEach(vectorStore::add);
        return docs.size();
    }

    private Document toDocument(Product p) {
        String text = "Tên: %s. Thương hiệu: %s. Danh mục: %s. Mô tả: %s".formatted(
                p.getName(), p.getBrand().getBrandName(), p.getCategory().getCategoryName(),
                p.getDescription() == null ? "" : p.getDescription());
        return new Document(p.getProductId().toString(), text, Map.<String, Object>of(
                "status", p.getStatus().name(),
                "categoryId", p.getCategory().getCategoryId().toString()));
    }
}