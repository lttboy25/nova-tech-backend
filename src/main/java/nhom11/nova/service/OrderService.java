package nhom11.nova.service;

import nhom11.nova.dto.order.*;
import nhom11.nova.enums.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

/**
 * nova
 * Author: Phi Hoàng
 * Date: 12/09/2026
 */
public interface OrderService {
    OrderResponseDTO createOrderFromCart(String email, OrderCreateFromCartRequestDTO requestDTO);
    OrderResponseDTO buyNow(String email, OrderBuyNowRequestDTO requestDTO);
    void cancelOrder(String email, String orderId);
    OrderResponseDTO getOrderDetail(String email, String orderId);
    OrderResponseDTO getOrderDetailByManager(String orderId);
    Page<OrderSummaryResponseDTO> getAllOrder(String email, Pageable pageable, OrderGetAllRequestDTO requestDTO);
    Page<OrderSummaryResponseDTO> getAllOrderByManager(Pageable pageable, OrderGetAllRequestDTO requestDTO);
    OrderResponseDTO updateOrderStatus(String orderId, OrderStatus newStatus);
    Page<OrderSummaryResponseDTO> getOrderHistory(String email, Pageable pageable);
    List<OrderSummaryResponseDTO> updateOrderStatusBatch(OrderUpdateStatusBatchRequestDTO requestDTO);
}
