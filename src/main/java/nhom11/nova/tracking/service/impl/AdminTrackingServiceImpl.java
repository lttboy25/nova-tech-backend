package nhom11.nova.tracking.service.impl;

import lombok.RequiredArgsConstructor;
import nhom11.nova.entity.Product;
import nhom11.nova.enums.ProductStatus;
import nhom11.nova.repository.ProductRepository;
import nhom11.nova.tracking.config.TrackingEvents;
import nhom11.nova.tracking.service.AdminTrackingService;
import nhom11.nova.tracking.service.TrackingService.Interest;
import nhom11.nova.tracking.service.TrackingService;
import org.bson.Document;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Số liệu tracking cho manager. Điểm quan tâm lấy từ TrackingService.interest (dùng chung với trang chủ, AI).
 * KPI và từ khóa dùng pipeline Mongo dạng Document thô (ổn định hơn Aggregation builder khi group 2 lần).
 */
@Service
@RequiredArgsConstructor
public class AdminTrackingServiceImpl implements AdminTrackingService {

    private static final String COLL = "user_events";
    private static final String ACTOR = "{$ifNull:['$userId','$visitorId']}";
    /** Số sản phẩm tối đa lấy về để lọc thêm (hết hàng, tỉ lệ thêm giỏ thấp). */
    private static final int SCAN_LIMIT = 500;

    private final MongoTemplate mongo;
    private final ProductRepository productRepository;
    private final TrackingService trackingService;

    // ---------- 1. KPI: kỳ này so với kỳ trước ----------
    @Override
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
                        + "cartAdds:{$sum:{$cond:[{$eq:['$type','ADD_TO_CART']},1,0]}},"
                        + "purchases:{$sum:{$cond:[{$eq:['$type','PURCHASE']},1,0]}},"
                        + "actors:{$addToSet:" + ACTOR + "}}}"),
                doc("{$project:{views:1,searches:1,zero:1,cartAdds:1,purchases:1,visitors:{$size:'$actors'}}}"));
        if (r.isEmpty()) return new Period(0, 0, 0, 0, 0, 0, null);
        Document d = r.get(0);
        return new Period(num(d, "views"), num(d, "visitors"), num(d, "searches"), num(d, "zero"),
                num(d, "cartAdds"), num(d, "purchases"), cartRate(from, to));
    }

    /** % cặp (khách, sản phẩm) đã xem rồi thêm giỏ trong kỳ. */
    private Double cartRate(Instant from, Instant to) {
        Document m = match(from, to);
        ((Document) m.get("$match"))
                .append("type", new Document("$in", List.of(TrackingEvents.VIEW_PRODUCT, TrackingEvents.ADD_TO_CART)))
                .append("productId", new Document("$ne", null));
        List<Document> r = agg(m,
                doc("{$group:{_id:{p:'$productId',a:" + ACTOR + "},"
                        + "v:{$max:{$cond:[{$eq:['$type','VIEW_PRODUCT']},1,0]}},"
                        + "c:{$max:{$cond:[{$eq:['$type','ADD_TO_CART']},1,0]}}}}"),
                doc("{$group:{_id:null,viewed:{$sum:'$v'},both:{$sum:{$multiply:['$v','$c']}}}}"));
        if (r.isEmpty() || num(r.get(0), "viewed") == 0) return null;
        return Math.round(num(r.get(0), "both") * 1000.0 / num(r.get(0), "viewed")) / 10.0;
    }

    // ---------- 2. Top sản phẩm theo điểm quan tâm ----------
    @Override
    public List<ProductStat> topInterest(int days, int limit) {
        return enrich(trackingService.interest(days, null, limit));
    }

    // ---------- 3. Được quan tâm nhưng đã hết hàng ----------
    @Override
    public List<ProductStat> hotOutOfStock(int days, int limit) {
        return enrich(trackingService.interest(days, null, SCAN_LIMIT)).stream()
                .filter(p -> p.stock() == null || p.stock() <= 0)
                .filter(p -> ProductStatus.ACTIVE.name().equals(p.status()))
                .limit(limit)
                .toList();
    }

    // ---------- 4. Xem nhiều nhưng ít thêm giỏ ----------
    @Override
    public List<ProductStat> lowCartRate(int days, int limit, int minViewers) {
        return enrich(trackingService.interest(days, null, SCAN_LIMIT)).stream()
                .filter(p -> p.viewers() >= minViewers && p.cartRate() != null)
                .filter(p -> p.stock() != null && p.stock() > 0)                       // hết hàng thì không thêm giỏ được
                .sorted(Comparator.comparingDouble(ProductStat::cartRate)
                        .thenComparing(Comparator.comparingLong(ProductStat::viewers).reversed()))
                .limit(limit)
                .toList();
    }

    // ---------- 5. Mức độ quan tâm của nhiều sản phẩm (cột ở trang hết hàng) ----------
    @Override
    public Map<String, Interest> interestOf(Collection<String> ids, int days) {
        if (ids == null || ids.isEmpty()) return Map.of();
        Map<String, Interest> out = new LinkedHashMap<>();
        ids.forEach(id -> out.put(id, Interest.empty(id)));
        trackingService.interest(days, ids, 0).forEach(i -> out.put(i.productId(), i));
        return out;
    }

    // ---------- 6. Từ khóa tìm kiếm ----------
    @Override
    public List<KeywordStat> keywords(int days, int limit, boolean zeroOnly) {
        Instant now = Instant.now();
        Document m = match(now.minus(days, ChronoUnit.DAYS), now);
        Document cond = (Document) m.get("$match");
        cond.append("type", TrackingEvents.SEARCH).append("query", new Document("$ne", null));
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

    /** Ghép điểm quan tâm với thông tin sản phẩm trong MySQL (bỏ sản phẩm đã bị xóa), giữ thứ tự theo điểm. */
    private List<ProductStat> enrich(List<Interest> rows) {
        List<UUID> ids = rows.stream().map(i -> toUuid(i.productId())).filter(Objects::nonNull).toList();
        Map<UUID, Product> byId = productRepository.findAllById(ids).stream()
                .collect(Collectors.toMap(Product::getProductId, p -> p));

        List<ProductStat> out = new ArrayList<>();
        for (Interest i : rows) {
            UUID id = toUuid(i.productId());
            Product p = id == null ? null : byId.get(id);
            if (p == null) continue;
            out.add(new ProductStat(
                    id.toString(), p.getName(),
                    p.getBrand() == null ? null : p.getBrand().getBrandName(),
                    p.getCategory() == null ? null : p.getCategory().getCategoryName(),
                    p.getPrice(), p.getStock(),
                    p.getStatus() == null ? null : p.getStatus().name(),
                    i.views(), i.viewers(), i.cartAdders(), i.buyers(), i.people(),
                    i.score(), i.cartRate()));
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
