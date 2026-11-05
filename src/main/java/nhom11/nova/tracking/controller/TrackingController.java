package nhom11.nova.tracking.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import nhom11.nova.dto.auth.response.Response;
import nhom11.nova.tracking.dto.TrackingEventRequest;
import nhom11.nova.tracking.service.TrackingService;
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

    public record TrendingProduct(UUID productId, String name, BigDecimal price) {}

    @GetMapping("/top-products")
    public Response<List<TrendingProduct>> top(@RequestParam(defaultValue = "7") int days,
                                               @RequestParam(defaultValue = "5") int limit) {
        var list = trackingService.topProducts(Math.min(days, 90), Math.min(limit, 20), null).stream()
                .map(p -> new TrendingProduct(p.getProductId(), p.getName(), p.getPrice()))
                .toList();
        return Response.success("OK", list);
    }

    private String currentUserId() {
        Authentication a = SecurityContextHolder.getContext().getAuthentication();
        return (a == null || a instanceof AnonymousAuthenticationToken || !a.isAuthenticated())
                ? null : a.getName();       // a.getName() = subject của JWT
    }
}
