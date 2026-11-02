package nhom11.nova.controller;

import lombok.RequiredArgsConstructor;
import nhom11.nova.dto.order.OrderCreateFromCartRequestDTO;
import nhom11.nova.dto.order.OrderGetAllRequestDTO;
import nhom11.nova.dto.order.OrderUpdateStatusBatchRequestDTO;
import nhom11.nova.enums.OrderStatus;
import nhom11.nova.service.OrderService;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

/**
 * nova
 * Author: Phi Hoàng
 * Date: 17/09/2026
 */
@RestController
@RequestMapping("/order")
@RequiredArgsConstructor
public class OrderController {
    private final OrderService orderService;

    @PostMapping("/from-cart")
    public ResponseEntity<?> createOrderFromCart(Principal principal, @RequestBody OrderCreateFromCartRequestDTO requestDTO){
        String email = principal.getName();
        return ResponseEntity.ok(orderService.createOrderFromCart(email, requestDTO));
    }

    @PatchMapping("/{orderId}/cancel")
    public ResponseEntity<?> cancelOrder(Principal principal, @PathVariable String orderId){
        String email = principal.getName();
        orderService.cancelOrder(email, orderId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{orderId}")
    public ResponseEntity<?> getOrderDetail(Principal principal, @PathVariable String orderId){
        String email = principal.getName();
        return ResponseEntity.ok(orderService.getOrderDetail(email, orderId));
    }

    @GetMapping
    public ResponseEntity<?> getAllOrder(
            Principal principal, @ModelAttribute OrderGetAllRequestDTO requestDTO, Pageable pageable){
        String email = principal.getName();
        return ResponseEntity.ok(orderService.getAllOrder(email, pageable, requestDTO));
    }

    @GetMapping("/admin")
    @PreAuthorize("hasRole('ROLE_MANAGER')")
    public ResponseEntity<?> getAllOrderByManager(@ModelAttribute OrderGetAllRequestDTO requestDTO, Pageable pageable){
        return ResponseEntity.ok(orderService.getAllOrderByManager(pageable, requestDTO));
    }

    @GetMapping("/admin/{orderId}")
    @PreAuthorize("hasRole('ROLE_MANAGER')")
    public ResponseEntity<?> getOrderDetailByManager(@PathVariable String orderId){
        return ResponseEntity.ok(orderService.getOrderDetailByManager(orderId));
    }

    @PatchMapping("/admin/{orderId}")
    @PreAuthorize("hasRole('ROLE_MANAGER')")
    public ResponseEntity<?> updateOrderStatus(@PathVariable String orderId, @RequestParam OrderStatus status){
        return ResponseEntity.ok(orderService.updateOrderStatus(orderId, status));
    }

    @GetMapping("/history")
    public ResponseEntity<?> getOrderHistory(Principal principal, Pageable pageable){
        String email = principal.getName();
        return ResponseEntity.ok(orderService.getOrderHistory(email, pageable));
    }

    @PatchMapping("/admin/status")
    @PreAuthorize("hasRole('ROLE_MANAGER')")
    public ResponseEntity<?> updateOrderStatusBatch(@RequestBody OrderUpdateStatusBatchRequestDTO requestDTO){
        return ResponseEntity.ok(orderService.updateOrderStatusBatch(requestDTO));
    }
}
