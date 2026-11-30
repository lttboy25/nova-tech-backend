package nhom11.nova.tracking.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import nhom11.nova.entity.Product;
import nhom11.nova.enums.ProductStatus;
import nhom11.nova.repository.ProductRepository;
import nhom11.nova.tracking.dto.TrackingEventRequest;
import nhom11.nova.tracking.entity.UserEvent;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.ConditionalOperators;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class TrackingService {

    private static final Set<String> ALLOWED = Set.of("VIEW_PRODUCT", "SEARCH", "ADD_TO_CART");

    private final MongoTemplate mongoTemplate;
    private final ProductRepository productRepository;

    // ---------- GHI ----------
    public int record(List<TrackingEventRequest> events, String userId) {
        List<UserEvent> docs = events.stream()
                .limit(20)
                .filter(e -> ALLOWED.contains(e.type()))
                .filter(e -> isUuid(e.visitorId()))                          // MỚI: bắt buộc có visitorId hợp lệ
                .filter(e -> "SEARCH".equals(e.type()) ? notBlank(e.query()) : isUuid(e.productId()))
                .map(e -> UserEvent.builder()
                        .type(e.type())
                        .visitorId(e.visitorId())
                        .userId(userId)
                        .productId(isUuid(e.productId()) ? e.productId() : null)
                        .query(e.query() == null ? null : e.query().trim().toLowerCase())
                        .resultCount("SEARCH".equals(e.type()) ? e.resultCount() : null)   // MỚI
                        .source(e.source())                                                // MỚI
                        .createdAt(Instant.now())
                        .build())
                .toList();
        if (!docs.isEmpty()) mongoTemplate.insert(docs, UserEvent.class);
        return docs.size();
    }

    // ---------- ĐỌC: top sản phẩm được quan tâm ----------
    public record TopProduct(String productId, long score) {}

    @Cacheable(value = "trending", key = "#days + '-' + #limit + '-' + #maxPrice")
    public List<Product> topProducts(int days, int limit, BigDecimal maxPrice) {
        Instant since = Instant.now().minus(days, ChronoUnit.DAYS);

        Aggregation agg = Aggregation.newAggregation(
                Aggregation.match(Criteria.where("type").is("VIEW_PRODUCT")
                        .and("productId").ne(null)
                        .and("createdAt").gte(since)),
                Aggregation.project("productId")
                        .and(ConditionalOperators.ifNull("userId").thenValueOf("visitorId")).as("actor"),
                Aggregation.group("productId", "actor"),                 // 1 người = 1 lượt
                Aggregation.group("productId").count().as("score"),      // đếm số người
                Aggregation.project("score").and("productId").previousOperation(),
                Aggregation.sort(Sort.Direction.DESC, "score"),
                Aggregation.limit(limit * 3L));

        List<UUID> ids = mongoTemplate.aggregate(agg, "user_events", TopProduct.class)
                .getMappedResults().stream()
                .map(t -> UUID.fromString(t.productId()))
                .toList();

        Map<UUID, Product> byId = productRepository.findAllById(ids).stream()
                .collect(Collectors.toMap(Product::getProductId, p -> p));

        List<Product> result = new ArrayList<>(ids.stream()
                .map(byId::get)
                .filter(Objects::nonNull)
                .filter(p -> isAvailable(p, maxPrice))
                .limit(limit)
                .toList());

        // 6c. Fallback khi chưa đủ dữ liệu
        if (result.size() < limit) {
            Set<UUID> have = result.stream().map(Product::getProductId).collect(Collectors.toSet());
            productRepository.findAll(PageRequest.of(0, limit * 3, Sort.by(Sort.Direction.DESC, "createdAt")))
                    .stream()
                    .filter(p -> !have.contains(p.getProductId()))
                    .filter(p -> isAvailable(p, maxPrice))
                    .limit(limit - result.size())
                    .forEach(result::add);
        }
        return result;
    }

    private boolean isAvailable(Product p, BigDecimal maxPrice) {
        return p.getStatus() == ProductStatus.ACTIVE && p.getStock() > 0
                && (maxPrice == null || p.getPrice().compareTo(maxPrice) <= 0);
    }

    private boolean notBlank(String s) { return s != null && !s.isBlank(); }
    private boolean isUuid(String s) {
        if (s == null) return false;
        try { UUID.fromString(s); return true; } catch (Exception e) { return false; }
    }}
