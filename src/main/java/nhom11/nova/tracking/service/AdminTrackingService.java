package nhom11.nova.tracking.service;

import lombok.RequiredArgsConstructor;
import nhom11.nova.entity.Product;
import nhom11.nova.enums.ProductStatus;
import nhom11.nova.repository.ProductRepository;
import org.bson.Document;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Số liệu tracking cho manager. Dùng pipeline Mongo dạng Document thô
 * (ổn định hơn Aggregation builder khi group 2 lần).
 * "Người" = userId nếu đã đăng nhập, không thì visitorId.
 */
@Service
@RequiredArgsConstructor
public class AdminTrackingService {

    private static final String COLL = "user_events";
    private static final String ACTOR = "{$ifNull:['$userId','$visitorId']}";

    private final MongoTemplate mongo;
    private final ProductRepository productRepository;

    // ---------- DTO ----------
    public record Period(long views, long visitors, long searches, long zeroSearches) {}
    public record Overview(Period current, Period previous) {}
    public record ProductStat(String productId, String name, String brand, String category,
                              BigDecimal price, Integer stock, String status, long views, long viewers) {}
    public record KeywordStat(String keyword, long searches, long searchers, Double avgResults, long zeroResults) {}

    // ---------- 1. KPI: kỳ này so với kỳ trước ----------
    public Overview overview(int days) {
        Instant now = Instant.now();
        Instant mid = now.minus(days, ChronoUnit.DAYS);
        Instant start = now.minus(2L * days, ChronoUnit.DAYS);
        return new Overview(period(mid, now), period(start, mid));
    }

    private Period period(Instant from, Instant to) {
        List<Document> r = agg(
                match(from, to),
                doc("{$group:{_id:null,"
                        + "views:{$sum:{$cond:[{$eq:['$type','VIEW_PRODUCT']},1,0]}},"
                        + "searches:{$sum:{$cond:[{$eq:['$type','SEARCH']},1,0]}},"
                        + "zero:{$sum:{$cond:[{$and:[{$eq:['$type','SEARCH']},{$eq:['$resultCount',0]}]},1,0]}},"
                        + "actors:{$addToSet:" + ACTOR + "}}}"),
                doc("{$project:{views:1,searches:1,zero:1,visitors:{$size:'$actors'}}}"));
        if (r.isEmpty()) return new Period(0, 0, 0, 0);
        Document d = r.get(0);
        return new Period(num(d, "views"), num(d, "visitors"), num(d, "searches"), num(d, "zero"));
    }

    // ---------- 2. Top sản phẩm được xem ----------
    public List<ProductStat> topViewed(int days, int limit) {
        return enrich(viewRows(days, limit));
    }

    // ---------- 3. Nhiều người xem nhưng đã hết hàng ----------
    public List<ProductStat> hotOutOfStock(int days, int limit) {
        return enrich(viewRows(days, Math.min(limit * 10, 300))).stream()
                .filter(p -> p.stock() == null || p.stock() <= 0)
                .filter(p -> ProductStatus.ACTIVE.name().equals(p.status()))
                .limit(limit)
                .toList();
    }

    // ---------- 4. Số người xem của nhiều sản phẩm (cột ở trang hết hàng) ----------
    public Map<String, Long> viewersOf(Collection<String> ids, int days) {
        if (ids == null || ids.isEmpty()) return Map.of();
        Instant now = Instant.now();
        Document m = match(now.minus(days, ChronoUnit.DAYS), now);
        ((Document) m.get("$match")).append("type", "VIEW_PRODUCT").append("productId", new Document("$in", ids));
        List<Document> rows = agg(m,
                doc("{$group:{_id:'$productId',actors:{$addToSet:" + ACTOR + "}}}"),
                doc("{$project:{viewers:{$size:'$actors'}}}"));
        Map<String, Long> out = new HashMap<>();
        rows.forEach(d -> out.put(d.getString("_id"), num(d, "viewers")));
        return out;
    }

    // ---------- 5. Từ khóa tìm kiếm ----------
    public List<KeywordStat> keywords(int days, int limit, boolean zeroOnly) {
        Instant now = Instant.now();
        Document m = match(now.minus(days, ChronoUnit.DAYS), now);
        Document cond = (Document) m.get("$match");
        cond.append("type", "SEARCH").append("query", new Document("$ne", null));
        if (zeroOnly) cond.append("resultCount", 0);

        List<Document> rows = agg(m,
                doc("{$group:{_id:'$query',searches:{$sum:1},avg:{$avg:'$resultCount'},"
                        + "zero:{$sum:{$cond:[{$eq:['$resultCount',0]},1,0]}},"
                        + "actors:{$addToSet:" + ACTOR + "}}}"),
                doc("{$project:{searches:1,avg:1,zero:1,searchers:{$size:'$actors'}}}"),
                doc("{$sort:{searches:-1}}"),
                new Document("$limit", limit));
        return rows.stream().map(d -> new KeywordStat(
                d.getString("_id"), num(d, "searches"), num(d, "searchers"),
                d.get("avg") instanceof Number n ? n.doubleValue() : null, num(d, "zero"))).toList();
    }

    // ================= nội bộ =================

    private List<Document> viewRows(int days, int limit) {
        Instant now = Instant.now();
        Document m = match(now.minus(days, ChronoUnit.DAYS), now);
        ((Document) m.get("$match")).append("type", "VIEW_PRODUCT").append("productId", new Document("$ne", null));
        return agg(m,
                doc("{$group:{_id:'$productId',views:{$sum:1},actors:{$addToSet:" + ACTOR + "}}}"),
                doc("{$project:{views:1,viewers:{$size:'$actors'}}}"),
                doc("{$sort:{viewers:-1,views:-1}}"),
                new Document("$limit", limit));
    }

    private List<ProductStat> enrich(List<Document> rows) {
        List<UUID> ids = rows.stream().map(d -> toUuid(d.getString("_id"))).filter(Objects::nonNull).toList();
        Map<UUID, Product> byId = productRepository.findAllById(ids).stream()
                .collect(Collectors.toMap(Product::getProductId, p -> p));

        List<ProductStat> out = new ArrayList<>();
        for (Document d : rows) {
            UUID id = toUuid(d.getString("_id"));
            Product p = id == null ? null : byId.get(id);
            if (p == null) continue;                       // sản phẩm đã bị xóa khỏi MySQL
            out.add(new ProductStat(
                    id.toString(), p.getName(),
                    p.getBrand() == null ? null : p.getBrand().getBrandName(),          // kiểm tra tên getter
                    p.getCategory() == null ? null : p.getCategory().getCategoryName(), // kiểm tra tên getter
                    p.getPrice(), p.getStock(),
                    p.getStatus() == null ? null : p.getStatus().name(),
                    num(d, "views"), num(d, "viewers")));
        }
        return out;
    }

    private static Document match(Instant from, Instant to) {
        return new Document("$match", new Document("createdAt",
                new Document("$gte", Date.from(from)).append("$lt", Date.from(to))));
    }

    private List<Document> agg(Document... stages) {
        return mongo.getCollection(COLL).aggregate(Arrays.asList(stages)).allowDiskUse(true).into(new ArrayList<>());
    }

    private static Document doc(String json) { return Document.parse(json); }

    private static long num(Document d, String key) {
        return d.get(key) instanceof Number n ? n.longValue() : 0L;
    }

    private static UUID toUuid(String s) {
        try { return s == null ? null : UUID.fromString(s); } catch (Exception e) { return null; }
    }
}