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

    /** Sản phẩm kèm số người đã xem trong khoảng thời gian (views = 0: sản phẩm bù khi chưa đủ dữ liệu). */
    public record Trending(Product product, long views) {}

    /** Giữ cho ConsultServiceImpl (AI) dùng như cũ. */
    public List<Product> topProducts(int days, int limit, BigDecimal maxPrice) {
        return trending(days, limit, maxPrice, null).stream().map(Trending::product).toList();
    }

    /**
     * Top sản phẩm được XEM nhiều nhất: mỗi người (userId, hoặc visitorId nếu chưa đăng nhập) tính 1 lượt / sản phẩm.
     * categoryId != null -> chỉ xét sản phẩm thuộc danh mục đó (dùng cho trang /products?category=...).
     */
    @Cacheable(value = "trending", key = "#days + '-' + #limit + '-' + #maxPrice + '-' + #categoryId")
    public List<Trending> trending(int days, int limit, BigDecimal maxPrice, UUID categoryId) {
        Instant since = Instant.now().minus(days, ChronoUnit.DAYS);

        Criteria match = Criteria.where("type").is("VIEW_PRODUCT").and("createdAt").gte(since);
        List<Product> inCategory = null;
        if (categoryId != null) {
            inCategory = productRepository.findByCategory_CategoryIdAndStatus(categoryId, ProductStatus.ACTIVE);
            if (inCategory.isEmpty()) return List.of();
            // Mỗi trường chỉ được 1 điều kiện trong Criteria -> dùng "in" thay cho "ne(null)"
            match = match.and("productId").in(inCategory.stream().map(p -> p.getProductId().toString()).toList());
        } else {
            match = match.and("productId").ne(null);
        }

        Aggregation agg = Aggregation.newAggregation(
                Aggregation.match(match),
                Aggregation.project("productId")
                        .and(ConditionalOperators.ifNull("userId").thenValueOf("visitorId")).as("actor"),
                Aggregation.group("productId", "actor"),                 // 1 người = 1 lượt
                Aggregation.group("productId").count().as("score"),      // đếm số người
                Aggregation.project("score").and("productId").previousOperation(),
                Aggregation.sort(Sort.Direction.DESC, "score"),
                Aggregation.limit(limit * 3L));

        List<TopProduct> top = mongoTemplate.aggregate(agg, "user_events", TopProduct.class).getMappedResults();
        List<UUID> ids = top.stream().map(t -> UUID.fromString(t.productId())).toList();
        Map<UUID, Long> views = top.stream()
                .collect(Collectors.toMap(t -> UUID.fromString(t.productId()), TopProduct::score, (a, b) -> a));

        Map<UUID, Product> byId = productRepository.findAllById(ids).stream()
                .collect(Collectors.toMap(Product::getProductId, p -> p));

        List<Trending> result = new ArrayList<>(ids.stream()
                .map(byId::get)
                .filter(Objects::nonNull)
                .filter(p -> isAvailable(p, maxPrice))
                .limit(limit)
                .map(p -> new Trending(p, views.getOrDefault(p.getProductId(), 0L)))
                .toList());

        // Fallback khi chưa đủ dữ liệu: bù bằng sản phẩm mới nhất (views = 0)
        if (result.size() < limit) {
            Set<UUID> have = result.stream().map(t -> t.product().getProductId()).collect(Collectors.toSet());
            List<Product> pool = inCategory != null
                    ? inCategory.stream().sorted(Comparator.comparing(Product::getCreatedAt,
                            Comparator.nullsLast(Comparator.reverseOrder()))).toList()
                    : productRepository.findAll(PageRequest.of(0, limit * 3, Sort.by(Sort.Direction.DESC, "createdAt"))).getContent();
            pool.stream()
                    .filter(p -> !have.contains(p.getProductId()))
                    .filter(p -> isAvailable(p, maxPrice))
                    .limit(limit - result.size())
                    .forEach(p -> result.add(new Trending(p, 0L)));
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
