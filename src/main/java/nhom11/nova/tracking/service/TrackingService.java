package nhom11.nova.tracking.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import nhom11.nova.entity.Product;
import nhom11.nova.enums.ProductStatus;
import nhom11.nova.repository.ProductRepository;
import nhom11.nova.tracking.dto.TrackingEventRequest;
import nhom11.nova.tracking.entity.UserEvent;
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
                .limit(20)                                          // chặn gửi quá nhiều
                .filter(e -> ALLOWED.contains(e.type()))            // chỉ nhận loại hợp lệ
                .filter(e -> "SEARCH".equals(e.type()) ? notBlank(e.query()) : isUuid(e.productId()))
                .map(e -> UserEvent.builder()
                        .type(e.type())
                        .visitorId(e.visitorId())
                        .userId(userId)
                        .productId(isUuid(e.productId()) ? e.productId() : null)
                        .query(e.query() == null ? null : e.query().trim().toLowerCase())
                        .createdAt(Instant.now())                   // server gắn giờ
                        .build())
                .toList();
        if (!docs.isEmpty()) mongoTemplate.insert(docs, UserEvent.class);
        return docs.size();
    }

    // ---------- ĐỌC: top sản phẩm được quan tâm ----------
    public record TopProduct(String productId, long score) {}

    public List<Product> topProducts(int days, int limit, BigDecimal maxPrice) {
        Instant since = Instant.now().minus(days, ChronoUnit.DAYS);

        Aggregation agg = Aggregation.newAggregation(
                Aggregation.match(Criteria.where("type").in("VIEW_PRODUCT", "ADD_TO_CART")
                        .and("productId").ne(null)
                        .and("createdAt").gte(since)),
                Aggregation.group("productId")
                        // thêm giỏ hàng = 5 điểm, xem = 1 điểm
                        .sum(ConditionalOperators.when(Criteria.where("type").is("ADD_TO_CART"))
                                .then(5).otherwise(1)).as("score"),
                Aggregation.project("score").and("productId").previousOperation(),
                Aggregation.sort(Sort.Direction.DESC, "score"),
                Aggregation.limit(limit * 3L));                     // lấy dư vì còn bước lọc bằng DB

        List<UUID> ids = mongoTemplate.aggregate(agg, "user_events", TopProduct.class)
                .getMappedResults().stream()
                .map(t -> UUID.fromString(t.productId()))
                .toList();

        Map<UUID, Product> byId = productRepository.findAllById(ids).stream()
                .collect(Collectors.toMap(Product::getProductId, p -> p));

        return ids.stream()
                .map(byId::get)
                .filter(Objects::nonNull)                           // id không còn trong MySQL thì bỏ
                .filter(p -> p.getStatus() == ProductStatus.ACTIVE && p.getStock() > 0)
                .filter(p -> maxPrice == null || p.getPrice().compareTo(maxPrice) <= 0)
                .limit(limit)
                .toList();
    }

    private boolean notBlank(String s) { return s != null && !s.isBlank(); }
    private boolean isUuid(String s) {
        try { UUID.fromString(s); return true; } catch (Exception e) { return false; }
    }
}
