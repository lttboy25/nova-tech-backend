package nhom11.nova.tracking.controller;

import lombok.RequiredArgsConstructor;
import nhom11.nova.dto.auth.response.Response;
import nhom11.nova.tracking.service.AdminTrackingService;
import nhom11.nova.tracking.service.AdminTrackingService.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Đặt dưới /admin/tracking (KHÔNG đặt dưới /tracking vì /tracking/** đang permitAll).
 * SecurityConfig: anyRequest().authenticated() + @PreAuthorize ở đây => chỉ MANAGER.
 */
@RestController
@RequestMapping("/admin/tracking")
@RequiredArgsConstructor
@PreAuthorize("hasRole('MANAGER')")
public class AdminTrackingController {

    private final AdminTrackingService service;

    private static int days(int d)  { return Math.max(1, Math.min(d, 90)); }
    private static int limit(int l) { return Math.max(1, Math.min(l, 50)); }

    @GetMapping("/overview")
    public Response<Overview> overview(@RequestParam(defaultValue = "7") int days) {
        return Response.success("OK", service.overview(days(days)));
    }

    @GetMapping("/top-products")
    public Response<List<ProductStat>> top(@RequestParam(defaultValue = "7") int days,
                                           @RequestParam(defaultValue = "10") int limit) {
        return Response.success("OK", service.topViewed(days(days), limit(limit)));
    }

    @GetMapping("/hot-out-of-stock")
    public Response<List<ProductStat>> hotOutOfStock(@RequestParam(defaultValue = "7") int days,
                                                     @RequestParam(defaultValue = "10") int limit) {
        return Response.success("OK", service.hotOutOfStock(days(days), limit(limit)));
    }

    @GetMapping("/search-keywords")
    public Response<List<KeywordStat>> keywords(@RequestParam(defaultValue = "7") int days,
                                                @RequestParam(defaultValue = "10") int limit) {
        return Response.success("OK", service.keywords(days(days), limit(limit), false));
    }

    @GetMapping("/zero-result-searches")
    public Response<List<KeywordStat>> zeroResult(@RequestParam(defaultValue = "7") int days,
                                                  @RequestParam(defaultValue = "10") int limit) {
        return Response.success("OK", service.keywords(days(days), limit(limit), true));
    }

    /** ids phân cách bằng dấu phẩy, tối đa 100 */
    @GetMapping("/product-views")
    public Response<Map<String, Long>> productViews(@RequestParam List<String> ids,
                                                    @RequestParam(defaultValue = "7") int days) {
        List<String> capped = ids.stream().limit(100).toList();
        return Response.success("OK", service.viewersOf(capped, days(days)));
    }
}