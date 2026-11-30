package nhom11.nova.tracking.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import nhom11.nova.dto.auth.response.Response;
import nhom11.nova.tracking.dto.TrackingEventRequest;
import nhom11.nova.tracking.service.TrackingService;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/tracking")
@RequiredArgsConstructor
public class TrackingController {

    private final TrackingService trackingService;

    @PostMapping("/events")
    public Response<Integer> events(@RequestBody List<@Valid TrackingEventRequest> events) {
        return Response.success("OK", trackingService.record(events, currentUserId()));
    }

    /** views = số người đã xem sản phẩm trong `days` ngày (0 = sản phẩm bù khi chưa đủ dữ liệu xem). */
    public record TrendingProduct(UUID productId, String name, BigDecimal price, long views) {}

    @GetMapping("/top-products")
    public Response<List<TrendingProduct>> top(@RequestParam(defaultValue = "7") int days,
                                               @RequestParam(defaultValue = "5") int limit,
                                               @RequestParam(required = false) UUID categoryId) {
        int d = Math.max(1, Math.min(days, 90));
        int l = Math.max(1, Math.min(limit, 20));
        var list = trackingService.trending(d, l, null, categoryId).stream()
                .map(t -> new TrendingProduct(t.product().getProductId(), t.product().getName(),
                        t.product().getPrice(), t.views()))
                .toList();
        return Response.success("OK", list);
    }

    private String currentUserId() {
        Authentication a = SecurityContextHolder.getContext().getAuthentication();
        return (a == null || a instanceof AnonymousAuthenticationToken || !a.isAuthenticated())
                ? null : a.getName();       // a.getName() = subject của JWT
    }
}
