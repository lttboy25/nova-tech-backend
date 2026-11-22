package nhom11.nova.controller;

import lombok.RequiredArgsConstructor;
import nhom11.nova.dto.order.OrderCreateFromCartRequestDTO;
import nhom11.nova.dto.order.OrderGetAllRequestDTO;
import nhom11.nova.dto.order.OrderUpdateStatusBatchRequestDTO;
import nhom11.nova.enums.OrderStatus;
import nhom11.nova.service.OrderService;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import nhom11.nova.dto.auth.response.Response;
import nhom11.nova.dto.order.OrderResponseDTO;
import nhom11.nova.dto.order.OrderSummaryResponseDTO;
import org.springframework.data.domain.Page;
import java.util.List;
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
    public Response<OrderResponseDTO> createOrderFromCart(Principal principal, @RequestBody OrderCreateFromCartRequestDTO requestDTO){
        String email = principal.getName();
        return Response.success("Tạo đơn hàng thành công", orderService.createOrderFromCart(email, requestDTO));
    }

    @PatchMapping("/{orderId}/cancel")
    public Response<Void> cancelOrder(Principal principal, @PathVariable String orderId){
        String email = principal.getName();
        orderService.cancelOrder(email, orderId);
        return Response.success("Hủy đơn hàng thành công", null);
    }

    @GetMapping("/{orderId}")
    public Response<OrderResponseDTO> getOrderDetail(Principal principal, @PathVariable String orderId){
        String email = principal.getName();
        return Response.success("Lấy chi tiết đơn hàng thành công", orderService.getOrderDetail(email, orderId));
    }

    @GetMapping
    public Response<Page<OrderSummaryResponseDTO>> getAllOrder(
            Principal principal, @ModelAttribute OrderGetAllRequestDTO requestDTO,
            @PageableDefault(size = 10) Pageable pageable){
        String email = principal.getName();
        return Response.success("Lấy danh sách đơn hàng thành công", orderService.getAllOrder(email, pageable, requestDTO));
    }

    @GetMapping("/admin")
    @PreAuthorize("hasRole('MANAGER')")
    public Response<Page<OrderSummaryResponseDTO>> getAllOrderByManager(
            @ModelAttribute OrderGetAllRequestDTO requestDTO,
            @PageableDefault(size = 10) Pageable pageable){
        return Response.success("Lấy danh sách đơn hàng quản lý thành công", orderService.getAllOrderByManager(pageable, requestDTO));
    }

    @GetMapping("/admin/{orderId}")
    @PreAuthorize("hasRole('MANAGER')")
    public Response<OrderResponseDTO> getOrderDetailByManager(@PathVariable String orderId){
        return Response.success("Lấy chi tiết đơn hàng thành công", orderService.getOrderDetailByManager(orderId));
    }

    @PatchMapping("/admin/{orderId}")
    @PreAuthorize("hasRole('MANAGER')")
    public Response<OrderResponseDTO> updateOrderStatus(@PathVariable String orderId, @RequestParam OrderStatus status){
        return Response.success("Cập nhật trạng thái đơn hàng thành công", orderService.updateOrderStatus(orderId, status));
    }

    @GetMapping("/history")
    public Response<Page<OrderSummaryResponseDTO>> getOrderHistory(
            Principal principal, @PageableDefault(size = 10) Pageable pageable){
        String email = principal.getName();
        return Response.success("Lấy lịch sử mua hàng thành công", orderService.getOrderHistory(email, pageable));
    }

    @PatchMapping("/admin/status")
    @PreAuthorize("hasRole('MANAGER')")
    public Response<List<OrderSummaryResponseDTO>> updateOrderStatusBatch(@RequestBody OrderUpdateStatusBatchRequestDTO requestDTO){
        return Response.success("Cập nhật trạng thái đơn hàng hàng loạt thành công", orderService.updateOrderStatusBatch(requestDTO));
    }
}
