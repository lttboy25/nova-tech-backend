package nhom11.nova.service;

import nhom11.nova.dto.order.OrderBuyNowRequestDTO;
import nhom11.nova.dto.order.OrderCreateFromCartRequestDTO;
import nhom11.nova.dto.order.OrderResponseDTO;

/**
 * nova
 * Author: Phi Hoàng
 * Date: 12/09/2026
 */
public interface OrderService {
    OrderResponseDTO createOrderFromCart(String email, OrderCreateFromCartRequestDTO requestDTO);
    OrderResponseDTO buyNow(String email, OrderBuyNowRequestDTO requestDTO);
}
