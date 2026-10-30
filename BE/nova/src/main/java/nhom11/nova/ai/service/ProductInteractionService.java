package nhom11.nova.ai.service;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import lombok.RequiredArgsConstructor;
import nhom11.nova.ai.document.ProductDailyStat;
import nhom11.nova.ai.event.InteractionType;
import nhom11.nova.entity.Product;
import nhom11.nova.enums.ProductStatus;
import nhom11.nova.repository.ProductRepository;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductInteractionService {
    private final MongoTemplate mongo;
    private final ProductRepository productRepository;

    public record HotProductDto(UUID productId, String name, BigDecimal price, long score) {}

    // cùng actor + sản phẩm + loại: chỉ tính 1 lần / 30 phút (chống spam)
    private final Cache<String, Boolean> dedupe = Caffeine.newBuilder()
            .expireAfterWrite(Duration.ofMinutes(30)).maximumSize(200_000).build();

    public void record(String productId, String actor, InteractionType type) {
        if (dedupe.asMap().putIfAbsent(actor + "|" + productId + "|" + type, Boolean.TRUE) != null) return;
        String day = LocalDate.now().toString();
        mongo.upsert(
                Query.query(Criteria.where("_id").is(productId + "_" + day)),
                new Update().setOnInsert("productId", productId).setOnInsert("day", day).inc(type.field, 1),
                ProductDailyStat.class);
    }

    public List<HotProductDto> topHot(int days, int limit) {
        LocalDate today = LocalDate.now();
        List<ProductDailyStat> stats = mongo.find(Query.query(
                Criteria.where("day").gte(today.minusDays(days - 1L).toString())), ProductDailyStat.class);

        Map<String, Double> score = new HashMap<>();
        for (ProductDailyStat s : stats) {
            long age = ChronoUnit.DAYS.between(LocalDate.parse(s.getDay()), today);
            double pts = s.getViews() + s.getCarts() * 3 + s.getOrders() * 5;
            score.merge(s.getProductId(), pts * Math.pow(0.85, age), Double::sum);
        }
        List<UUID> ids = score.entrySet().stream()
                .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                .limit(limit * 3L).map(e -> UUID.fromString(e.getKey())).toList();

        Map<UUID, Product> byId = productRepository.findAllById(ids).stream()
                .collect(Collectors.toMap(Product::getProductId, p -> p));
        return ids.stream().map(byId::get)
                .filter(p -> p != null && p.getStatus() == ProductStatus.ACTIVE)
                .map(p -> new HotProductDto(p.getProductId(), p.getName(), p.getPrice(),
                        Math.round(score.get(p.getProductId().toString()))))
                .limit(limit).toList();
    }
}
