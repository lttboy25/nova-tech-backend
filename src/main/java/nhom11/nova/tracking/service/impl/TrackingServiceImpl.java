package nhom11.nova.tracking.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import nhom11.nova.entity.Product;
import nhom11.nova.enums.ProductStatus;
import nhom11.nova.repository.ProductRepository;
import nhom11.nova.tracking.config.TrackingEvents;
import nhom11.nova.tracking.config.TrackingWeights;
import nhom11.nova.tracking.dto.TrackingEventRequest;
import nhom11.nova.tracking.entity.UserEvent;
import nhom11.nova.tracking.service.TrackingService;
import org.bson.Document;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class TrackingServiceImpl implements TrackingService {

    private static final String COLL = "user_events";
    /** "Khách" = userId (email trong JWT) nếu đã đăng nhập, không thì visitorId của trình duyệt. */
    private static final String ACTOR = "{$ifNull:['$userId','$visitorId']}";

    private final MongoTemplate mongoTemplate;
    private final ProductRepository productRepository;
    private final TrackingWeights weights;

    // ---------- GHI ----------
    @Override
    public int record(List<TrackingEventRequest> events, String userId) {
        List<UserEvent> docs = events.stream()
                .limit(20)
                .filter(e -> TrackingEvents.FROM_CLIENT.contains(e.type()))   // FE không được gửi PURCHASE
                .filter(e -> isUuid(e.visitorId()))
                .filter(e -> TrackingEvents.SEARCH.equals(e.type()) ? notBlank(e.query()) : isUuid(e.productId()))
                .map(e -> UserEvent.builder()
                        .type(e.type())
                        .visitorId(e.visitorId())
                        .userId(userId)
                        .productId(isUuid(e.productId()) ? e.productId() : null)
                        .query(e.query() == null ? null : e.query().trim().toLowerCase())
                        .resultCount(TrackingEvents.SEARCH.equals(e.type()) ? e.resultCount() : null)
                        .source(e.source())
                        .createdAt(Instant.now())
                        .build())
                .toList();
        if (!docs.isEmpty()) mongoTemplate.insert(docs, UserEvent.class);
        return docs.size();
    }

    @Override
    public void recordServerEvent(String type, String userId, Collection<UUID> productIds, String source) {
        if (productIds == null || productIds.isEmpty() || userId == null) return;
        Instant now = Instant.now();
        List<UserEvent> docs = productIds.stream().filter(Objects::nonNull).distinct()
                .map(id -> UserEvent.builder()
                        .type(type).userId(userId).productId(id.toString()).source(source).createdAt(now)
                        .build())
                .toList();
        Runnable write = () -> {
            try {
                mongoTemplate.insert(docs, UserEvent.class);
            } catch (Exception e) {
                log.warn("Không ghi được sự kiện {} cho {}: {}", type, productIds, e.getMessage());
            }
        };
        // Ghi sau khi đơn hàng / giỏ hàng đã commit: giao dịch rollback thì không có sự kiện "ma"
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    write.run();
                }
            });
        } else {
            write.run();
        }
    }

    // ---------- ĐỌC: điểm quan tâm ----------
    /**
     * Pipeline:
     *  1. lọc sự kiện xem / thêm giỏ / mua trong khoảng thời gian
     *  2. gom theo (sản phẩm, khách): mỗi khách có cờ đã xem / đã thêm giỏ / đã mua (mỗi loại tính 1 lần)
     *  3. gom theo sản phẩm: đếm số khách mỗi loại
     *  4. điểm = viewers x w.view + cartAdders x w.addToCart + buyers x w.purchase
     */
    @Override
    public List<Interest> interest(int days, Collection<String> productIds, int limit) {
        if (productIds != null && productIds.isEmpty()) return List.of();
        Date since = Date.from(Instant.now().minus(days, ChronoUnit.DAYS));
        Document cond = new Document("createdAt", new Document("$gte", since))
                .append("type", new Document("$in", TrackingEvents.INTEREST))
                .append("productId", productIds == null
                        ? new Document("$ne", null)
                        : new Document("$in", new ArrayList<>(productIds)));

        List<Document> stages = new ArrayList<>(List.of(
                new Document("$match", cond),
                Document.parse("{$group:{_id:{p:'$productId',a:" + ACTOR + "},"
                        + "v:{$max:{$cond:[{$eq:['$type','VIEW_PRODUCT']},1,0]}},"
                        + "c:{$max:{$cond:[{$eq:['$type','ADD_TO_CART']},1,0]}},"
                        + "b:{$max:{$cond:[{$eq:['$type','PURCHASE']},1,0]}},"
                        + "n:{$sum:{$cond:[{$eq:['$type','VIEW_PRODUCT']},1,0]}}}}"),
                Document.parse("{$group:{_id:'$_id.p',views:{$sum:'$n'},viewers:{$sum:'$v'},"
                        + "cartAdders:{$sum:'$c'},buyers:{$sum:'$b'},"
                        + "viewedThenCarted:{$sum:{$multiply:['$v','$c']}},people:{$sum:1}}}"),
                new Document("$addFields", new Document("score", new Document("$add", List.of(
                        new Document("$multiply", List.of("$viewers", weights.getView())),
                        new Document("$multiply", List.of("$cartAdders", weights.getAddToCart())),
                        new Document("$multiply", List.of("$buyers", weights.getPurchase())))))),
                Document.parse("{$sort:{score:-1,viewers:-1,_id:1}}")));
        if (limit > 0) stages.add(new Document("$limit", limit));

        return mongoTemplate.getCollection(COLL).aggregate(stages).allowDiskUse(true)
                .into(new ArrayList<>()).stream()
                .map(d -> new Interest(d.getString("_id"), num(d, "views"), num(d, "viewers"),
                        num(d, "cartAdders"), num(d, "buyers"), num(d, "viewedThenCarted"),
                        num(d, "people"), num(d, "score")))
                .toList();
    }

    /**
     * Top sản phẩm được QUAN TÂM nhất (theo điểm), chỉ lấy sản phẩm đang bán và còn hàng.
     * categoryId != null -> chỉ xét sản phẩm thuộc danh mục đó (trang /products?category=...).
     * Chưa đủ dữ liệu thì bù bằng sản phẩm mới nhất (điểm 0).
     */
    @Override
    @Cacheable(value = "trending", key = "#days + '-' + #limit + '-' + #maxPrice + '-' + #categoryId")
    public List<Trending> trending(int days, int limit, BigDecimal maxPrice, UUID categoryId) {
        List<Product> inCategory = null;
        List<String> scope = null;
        if (categoryId != null) {
            inCategory = productRepository.findByCategory_CategoryIdAndStatus(categoryId, ProductStatus.ACTIVE);
            if (inCategory.isEmpty()) return List.of();
            scope = inCategory.stream().map(p -> p.getProductId().toString()).toList();
        }

        List<Interest> top = interest(days, scope, limit * 3);
        Map<UUID, Interest> stats = new LinkedHashMap<>();
        top.forEach(t -> {
            UUID id = toUuid(t.productId());
            if (id != null) stats.put(id, t);
        });
        Map<UUID, Product> byId = productRepository.findAllById(stats.keySet()).stream()
                .collect(Collectors.toMap(Product::getProductId, p -> p));

        List<Trending> result = new ArrayList<>(stats.keySet().stream()
                .map(byId::get)
                .filter(Objects::nonNull)
                .filter(p -> isAvailable(p, maxPrice))
                .limit(limit)
                .map(p -> new Trending(p, stats.get(p.getProductId())))
                .toList());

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
                    .forEach(p -> result.add(new Trending(p, Interest.empty(p.getProductId().toString()))));
        }
        return result;
    }

    private boolean isAvailable(Product p, BigDecimal maxPrice) {
        return p.getStatus() == ProductStatus.ACTIVE && p.getStock() > 0
                && (maxPrice == null || p.getPrice().compareTo(maxPrice) <= 0);
    }

    private static long num(Document d, String key) {
        return d.get(key) instanceof Number n ? n.longValue() : 0L;
    }

    private static UUID toUuid(String s) {
        try { return s == null ? null : UUID.fromString(s); } catch (Exception e) { return null; }
    }

    private boolean notBlank(String s) { return s != null && !s.isBlank(); }

    private boolean isUuid(String s) {
        if (s == null) return false;
        try { UUID.fromString(s); return true; } catch (Exception e) { return false; }
    }
}
