package nhom11.nova.ai.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import nhom11.nova.ai.config.AiRateLimiter;
import nhom11.nova.ai.document.OrderDraft;
import nhom11.nova.ai.service.OrderAutomationService;
import nhom11.nova.ai.service.ProductInteractionService;
import nhom11.nova.ai.service.ProductSearchService;
import nhom11.nova.ai.service.ProductVectorService;
import nhom11.nova.ai.tool.CustomerOrderTools;
import nhom11.nova.ai.tool.ManagerStatsTools;
import nhom11.nova.dto.auth.response.Response;
import nhom11.nova.dto.order.OrderResponseDTO;
import nhom11.nova.enums.ProductStatus;
import nhom11.nova.util.SecurityUtils;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;

@RestController
@RequestMapping("/ai")
@RequiredArgsConstructor
public class AiController {
    private final ChatClient chatClient;
    private final CustomerOrderTools customerTools;
    private final ManagerStatsTools managerTools;
    private final ProductSearchService searchService;
    private final ProductInteractionService interactions;
    private final ProductVectorService vectorService;
    private final OrderAutomationService automation;
    private final AiRateLimiter rateLimiter;

    public record ChatRequest(@NotBlank(message = "INVALID_KEY") @Size(max = 1000, message = "INVALID_KEY") String message,
                              @NotBlank(message = "INVALID_KEY") @Size(max = 64, message = "INVALID_KEY") String sessionId) {}
    public record DraftView(String draftId, String productName, int quantity, BigDecimal subtotal,
                            BigDecimal shippingFee, String paymentMethod, String recipientName,
                            String recipientPhone, String shippingAddress) {}
    public record ChatReply(String reply, DraftView draft) {}   // draft != null -> UI hiện thẻ xác nhận

    @PostMapping("/chat")
    public ResponseEntity<Response<ChatReply>> chat(@Valid @RequestBody ChatRequest req, Authentication auth) {
        String email = auth.getName();                        // sub của JWT
        UUID userId = SecurityUtils.getCurrentUserId();
        rateLimiter.check(email);

        var holder = new AtomicReference<OrderDraft>();
        var spec = chatClient.prompt().user(req.message())
                .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, userId + ":" + req.sessionId()))
                .toolContext(Map.of("email", email, "userId", userId.toString(), "draftHolder", holder));
        spec = SecurityUtils.isManager() ? spec.tools(managerTools) : spec.tools(customerTools);

        String text = spec.call().content();
        OrderDraft d = holder.get();
        DraftView view = d == null ? null : new DraftView(d.getId(), d.getProductName(), d.getQuantity(),
                d.getSubtotal(), d.getShippingFee(), d.getPaymentMethod().name(),
                d.getRecipientName(), d.getRecipientPhone(), d.getShippingAddress());
        return ResponseEntity.ok(Response.success("Success", new ChatReply(text, view)));
    }

    @PostMapping("/order-drafts/{id}/confirm")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<Response<OrderResponseDTO>> confirm(@PathVariable String id, Authentication auth) {
        return ResponseEntity.ok(Response.success("Order placed",
                automation.confirm(id, auth.getName(), SecurityUtils.getCurrentUserId())));
    }

    @PostMapping("/order-drafts/{id}/cancel")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<Response<Void>> cancel(@PathVariable String id) {
        automation.cancelDraft(id, SecurityUtils.getCurrentUserId());
        return ResponseEntity.ok(Response.success("Cancelled", null));
    }

    public record ProductHit(UUID productId, String name, BigDecimal price, Integer stock,
                             String brand, String category, ProductStatus status) {}

    @GetMapping("/search")
    public ResponseEntity<Response<List<ProductHit>>> search(@RequestParam String q, Authentication auth) {
        rateLimiter.check(auth.getName());
        var hits = searchService.search(q, 10).stream().map(p -> new ProductHit(p.getProductId(), p.getName(),
                p.getPrice(), p.getStock(), p.getBrand().getBrandName(), p.getCategory().getCategoryName(),
                p.getStatus())).toList();
        return ResponseEntity.ok(Response.success("Success", hits));
    }

    @GetMapping("/products/hot")
    public ResponseEntity<Response<List<ProductInteractionService.HotProductDto>>> hot(
            @RequestParam(defaultValue = "7") int days, @RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(Response.success("Success",
                interactions.topHot(Math.max(1, Math.min(days, 30)), Math.max(1, Math.min(limit, 50)))));
    }

    @PostMapping("/admin/reindex")
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<Response<Integer>> reindex() {
        return ResponseEntity.ok(Response.success("Reindexed", vectorService.reindexAll()));
    }
}
