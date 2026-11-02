package nhom11.nova.service.impl;

import lombok.RequiredArgsConstructor;
import nhom11.nova.dto.order.*;
import nhom11.nova.entity.*;
import nhom11.nova.enums.OrderStatus;
import nhom11.nova.enums.ShippingStatus;
import nhom11.nova.mapper.OrderDetailMapper;
import nhom11.nova.mapper.OrderMapper;
import nhom11.nova.repository.CartRepository;
import nhom11.nova.repository.OrderRepository;
import nhom11.nova.repository.UserRepository;
import nhom11.nova.repository.specification.OrderSpecification;
import nhom11.nova.service.OrderService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

/**
 * nova
 * Author: Phi Hoàng
 * Date: 12/09/2026
 */
@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {
    private final UserRepository userRepository;
    private final CartRepository cartRepository;
    private final OrderDetailMapper orderDetailMapper;
    private final OrderRepository orderRepository;
    private final OrderMapper orderMapper;

    private String generateOrderId(){
        String date = LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("ddMMyyyy"));

        String prefix = "ORD-"+date;

        int sequence = orderRepository.countOrderByOrderIdStartsWith(prefix) + 1;

        return prefix + "-" + String.format("%05d",sequence);
    }

    @Override
    @Transactional
    public OrderResponseDTO createOrderFromCart(String email, OrderCreateFromCartRequestDTO requestDTO) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(()->new RuntimeException("Không tìm thấy user với email: "+email));

        Cart cart = cartRepository.findByUser(user)
                .orElseThrow(()-> new RuntimeException("Không tìm thấy cart của user với email: "+email));

        List<UUID> cartItemIds =  requestDTO.getCartItemIds();
        if (cartItemIds == null || cartItemIds.isEmpty()) {
            throw new RuntimeException("Vui lòng chọn ít nhất một sản phẩm");
        }

        List<CartItem> cartItemsSelected = cart.getCartItems().stream()
                .filter(item -> cartItemIds.contains(item.getCartItemId()))
                .toList();

        if (cartItemsSelected.size() != cartItemIds.size()) {
            throw new RuntimeException(
                    "Một hoặc nhiều sản phẩm không thuộc giỏ hàng"
            );
        }

        Order order = Order.builder()
                .orderId(generateOrderId())
                .user(user)
                .build();

        cartItemsSelected.forEach(item -> {
                    OrderDetail orderDetail = orderDetailMapper.toOrderDetail(item);
                    orderDetail.calculateSubtotal();

                    order.addOrderDetail(orderDetail);
                    item.getProduct().updateStock(-item.getQuantity());
                    cart.removeItem(item);
                });

        order.calculateTotal();

        return orderMapper.toOrderResponseDTO(orderRepository.save(order));
    }

    @Override
    public OrderResponseDTO buyNow(String phone, OrderBuyNowRequestDTO requestDTO) {
        return null;
    }

    @Override
    @Transactional
    public void cancelOrder(String email, String orderId) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(()->new RuntimeException("Không tìm thấy user với email: "+email));
        Order order = orderRepository.findById(orderId)
                .orElseThrow(()->new RuntimeException("Không tim thấy order với id: "+orderId));

        if(!order.getUser().getId().equals(user.getId())){
            throw new RuntimeException("User với email: "+email +"- không được phép hủy đơn hàng này!");
        }

        order.cancel();
        syncShippingStatus(order);

        order.getOrderDetails()
                .forEach(orderDetail -> orderDetail.getProduct().updateStock(orderDetail.getQuantity()));
    }

    @Override
    public OrderResponseDTO getOrderDetail(String email, String orderId) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(()->new RuntimeException("Không tìm thấy user với email: "+email));
        Order order = orderRepository.findById(orderId)
                .orElseThrow(()->new RuntimeException("Không tim thấy order với id: "+orderId));

        if(!order.getUser().getId().equals(user.getId())){
            throw new RuntimeException("User không được phép xem chi tiết đơn hàng này!");
        }

        return orderMapper.toOrderResponseDTO(order);
    }

    @Override
    public OrderResponseDTO getOrderDetailByManager(String orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(()->new RuntimeException("Không tìm thấy đơn hàng với id: "+orderId));
        return orderMapper.toOrderResponseDTO(order);
    }

    @Override
    public Page<OrderSummaryResponseDTO> getAllOrder(String email, Pageable pageable, OrderGetAllRequestDTO requestDTO) {
        Specification<Order> specification =
                Specification.where(OrderSpecification.hasEmail(email))
                        .and(OrderSpecification.hasOrderStatus(requestDTO.getStatus()))
                        .and(OrderSpecification.hasKeyword(requestDTO.getKeyword()));

        Page<Order> orders = orderRepository.findAll(specification, pageable);
        return orders.map(orderMapper :: toOrderSummaryResponseDTO);
    }

    @Override
    public Page<OrderSummaryResponseDTO> getAllOrderByManager(Pageable pageable, OrderGetAllRequestDTO requestDTO) {
        Specification<Order> specification =
                Specification.where(OrderSpecification.hasUserId(requestDTO.getUserId()))
                        .and(OrderSpecification.hasOrderStatus(requestDTO.getStatus()))
                        .and(OrderSpecification.hasDate(requestDTO.getFromDate(), requestDTO.getToDate()))
                        .and(OrderSpecification.hasKeyword(requestDTO.getKeyword()));

        Page<Order> orders = orderRepository.findAll(specification, pageable);
        return orders.map(orderMapper :: toOrderSummaryResponseDTO);
    }

    private boolean isValidTransition(OrderStatus oldStatus, OrderStatus newStatus) {
        return switch (oldStatus){
            case PENDING -> newStatus == OrderStatus.CONFIRMED;
            case CONFIRMED -> newStatus == OrderStatus.SHIPPING;
            case SHIPPING -> newStatus == OrderStatus.DELIVERED;
            case DELIVERED, CANCELLED -> false;
        };
    }

    @Override
    public OrderResponseDTO updateOrderStatus(String orderId ,OrderStatus newStatus) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(()->new RuntimeException("Không tìm thấy đơn hàng với id: "+orderId));

        boolean valid = isValidTransition(order.getStatus(), newStatus);

        if(!valid){
            throw new RuntimeException("Không thể chuyển trạng thái từ "+order.getStatus()+" sang "+newStatus);
        }

        order.setStatus(newStatus);
        syncShippingStatus(order);

        return orderMapper.toOrderResponseDTO(orderRepository.save(order));
    }

    @Override
    public Page<OrderSummaryResponseDTO> getOrderHistory(String email, Pageable pageable) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(()->new RuntimeException("Không tìm thấy user với email: "+email));

        Page<Order> orders = orderRepository.getAllByUserAndStatus(user, OrderStatus.DELIVERED, pageable);

        return orders.map(orderMapper::toOrderSummaryResponseDTO);
    }

    @Override
    @Transactional
    public List<OrderSummaryResponseDTO> updateOrderStatusBatch(OrderUpdateStatusBatchRequestDTO requestDTO) {
        List<Order> orders = orderRepository.findAllByOrderIdIn(requestDTO.getOrderIds());

        if(orders.size() != requestDTO.getOrderIds().size()){
            throw new RuntimeException("Một hoặc nhiều đơn hàng không tồn tại!");
        }

        orders.forEach(order -> {
            boolean valid = isValidTransition(order.getStatus(), requestDTO.getNewStatus());
            if(!valid){
                throw new RuntimeException(
                        "Không thể chuyển trạng thái đơn hàng "+order.getOrderId()+" từ "+order.getStatus()+" sang "+ requestDTO.getNewStatus());
            }

            order.setStatus(requestDTO.getNewStatus());
            syncShippingStatus(order);
        });

        return orderRepository.saveAll(orders)
                .stream()
                .map(orderMapper::toOrderSummaryResponseDTO)
                .toList();
    }

    // Đơn chuyển sang Đang giao / Đã giao / Đã hủy thì cập nhật luôn bản ghi giao hàng
    private void syncShippingStatus(Order order) {
        Shipping shipping = order.getShipping();
        if (shipping == null) return;
        switch (order.getStatus()) {
            case SHIPPING -> shipping.updateStatus(ShippingStatus.SHIPPING);
            case DELIVERED -> shipping.updateStatus(ShippingStatus.DELIVERED);
            case CANCELLED -> shipping.updateStatus(ShippingStatus.CANCELLED);
            default -> { }
        }
    }
}
