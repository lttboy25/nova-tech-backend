package nhom11.nova.service.impl;

import lombok.RequiredArgsConstructor;

import nhom11.nova.dto.order.*;
import nhom11.nova.entity.*;
import nhom11.nova.enums.OrderStatus;
import nhom11.nova.enums.PaymentStatus;
import nhom11.nova.enums.ProductStatus;
import nhom11.nova.enums.ShippingStatus;
import nhom11.nova.exception.AppException;
import nhom11.nova.exception.ErrorCode;
import nhom11.nova.mapper.OrderDetailMapper;
import nhom11.nova.mapper.OrderMapper;
import nhom11.nova.repository.CartRepository;
import nhom11.nova.repository.OrderRepository;
import nhom11.nova.repository.ProductRepository;
import nhom11.nova.repository.ProductVariantRepository;
import nhom11.nova.repository.UserRepository;
import nhom11.nova.repository.specification.OrderSpecification;
import nhom11.nova.service.OrderService;
import nhom11.nova.service.PaymentService;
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
    private final ProductRepository productRepository;
    private final ProductVariantRepository variantRepository;
    private final PaymentService paymentService;

    /**
     * Khóa dòng và kiểm tra biến thể của một dòng hàng. Trả null nếu sản phẩm bán không theo biến thể.
     * Sản phẩm đã có biến thể mà dòng hàng chưa chọn (giỏ cũ) -> yêu cầu khách chọn lại.
     */
    private ProductVariant lockVariant(Product product, ProductVariant chosen, int quantity) {
        if (chosen == null) {
            if (product.hasVariants()) {
                throw new AppException(ErrorCode.VARIANT_REQUIRED,
                        "Vui lòng chọn phiên bản cho sản phẩm \"" + product.getName() + "\"");
            }
            return null;
        }
        ProductVariant v = variantRepository.findByIdForUpdate(chosen.getVariantId())
                .orElseThrow(() -> new AppException(ErrorCode.VARIANT_NOT_FOUND));
        if (!Boolean.TRUE.equals(v.getActive())) {
            throw new AppException(ErrorCode.VARIANT_NOT_FOUND,
                    "Phiên bản \"" + v.getName() + "\" của " + product.getName() + " không còn được bán");
        }
        if (quantity > v.getStock()) {
            throw new AppException(ErrorCode.INSUFFICIENT_STOCK,
                    "Phiên bản \"" + v.getName() + "\" chỉ còn " + v.getStock() + " sản phẩm");
        }
        return v;
    }

    private String generateOrderId(){
        String date = LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("ddMMyyyy"));

        String prefix = "ORD-"+date;

        int sequence = orderRepository.countOrderByOrderIdStartsWith(prefix) + 1;

        return prefix + "-" + String.format("%05d",sequence);
    }

    private void validateOrderId(String orderId) {
        if (orderId == null || !orderId.matches("ORD-\\d{8}-\\d{5}")) {
            throw new AppException(ErrorCode.INVALID_KEY, "Mã đơn hàng không đúng định dạng");
        }
    }

    private void validateDateRange(OrderGetAllRequestDTO requestDTO) {
        if (requestDTO.getFromDate() != null && requestDTO.getToDate() != null
                && requestDTO.getFromDate().isAfter(requestDTO.getToDate())) {
            throw new AppException(ErrorCode.INVALID_DATE_RANGE);
        }
    }

    @Override
    @Transactional
    public OrderResponseDTO createOrderFromCart(String email, OrderCreateFromCartRequestDTO requestDTO) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(()->new AppException(ErrorCode.USER_NOT_EXISTED));

        Cart cart = cartRepository.findByUser(user)
                .orElseThrow(()-> new AppException(ErrorCode.CART_NOT_FOUND));

        if (requestDTO == null) {
            throw new AppException(ErrorCode.NO_ITEM_SELECTED);
        }
        List<UUID> cartItemIds = requestDTO.getCartItemIds();
        if (cartItemIds == null || cartItemIds.isEmpty()) {
            throw new AppException(ErrorCode.NO_ITEM_SELECTED);
        }

        if (cartItemIds.stream().distinct().count() != cartItemIds.size()) {
            throw new AppException(ErrorCode.INVALID_KEY, "Danh sách sản phẩm bị trùng");
        }

        List<CartItem> cartItemsSelected = cart.getCartItems().stream()
                .filter(item -> cartItemIds.contains(item.getCartItemId()))
                .toList();

        if (cartItemsSelected.size() != cartItemIds.size()) {
            throw new AppException(ErrorCode.CART_ITEM_NOT_FOUND);
        }

        for (CartItem item : cartItemsSelected) {
            Product product = productRepository.findByIdForUpdate(item.getProduct().getProductId())
                    .orElseThrow(() -> new AppException(ErrorCode.PRODUCT_NOT_FOUND));
            if (product.getStatus() == ProductStatus.INACTIVE) {
                throw new AppException(ErrorCode.PRODUCT_DELETED);
            }
            if (item.getQuantity() > product.getStock()) {
                throw new AppException(ErrorCode.INSUFFICIENT_STOCK);
            }
            lockVariant(product, item.getVariant(), item.getQuantity());
        }

        Order order = Order.builder()
                .orderId(generateOrderId())
                .user(user)
                .build();

        cartItemsSelected.forEach(item -> {
            ProductVariant variant = item.getVariant();
            // Đơn giá chốt theo giá hiện tại: của biến thể nếu có, không thì của sản phẩm
            OrderDetail orderDetail = OrderDetail.builder()
                    .product(item.getProduct())
                    .variant(variant)
                    .variantName(variant != null ? variant.getName() : null)
                    .quantity(item.getQuantity())
                    .unitPrice(variant != null ? variant.getPrice() : item.getProduct().getPrice())
                    .build();
            orderDetail.calculateSubtotal();

            order.addOrderDetail(orderDetail);
            item.getProduct().updateStock(-item.getQuantity());
            if (variant != null) variant.updateStock(-item.getQuantity());
            cart.removeItem(item);
            // aiEvents.interaction(item.getProduct().getProductId(), InteractionType.ORDER);
        });

        order.calculateTotal();

        return orderMapper.toOrderResponseDTO(orderRepository.save(order));
    }

    @Override
    @Transactional
    public void cancelOrder(String email, String orderId) {
        validateOrderId(orderId);
        User user = userRepository.findByEmail(email)
                .orElseThrow(()->new AppException(ErrorCode.USER_NOT_EXISTED));
        Order order = orderRepository.findById(orderId)
                .orElseThrow(()->new AppException(ErrorCode.ORDER_NOT_FOUND));

        if(!order.getUser().getId().equals(user.getId())){
            throw new AppException(ErrorCode.ORDER_ACCESS_DENIED);
        }

        if (order.getStatus() != OrderStatus.PENDING && order.getStatus() != OrderStatus.CONFIRMED) {
            throw new AppException(ErrorCode.ORDER_INVALID_STATE);
        }
        // Đơn đã thanh toán (thẻ) thì khách không tự hủy được: hệ thống chưa có quy trình hoàn tiền,
        // khách liên hệ cửa hàng để Manager hủy đơn và hoàn tiền ngoài hệ thống.
        if (order.getPayment() != null && order.getPayment().getStatus() == PaymentStatus.PAYMENT_SUCCESS) {
            throw new AppException(ErrorCode.ORDER_INVALID_STATE,
                    "Đơn hàng đã được thanh toán. Vui lòng liên hệ cửa hàng để hủy đơn và hoàn tiền");
        }
        order.cancel();

        restoreStock(order);     // cộng lại kho sản phẩm và biến thể
        cancelShipping(order);   // khách hủy đơn -> vận đơn đang chờ cũng bị hủy
    }

    @Override
    public OrderResponseDTO getOrderDetail(String email, String orderId) {
        validateOrderId(orderId);
        User user = userRepository.findByEmail(email)
                .orElseThrow(()->new AppException(ErrorCode.USER_NOT_EXISTED));
        Order order = orderRepository.findById(orderId)
                .orElseThrow(()->new AppException(ErrorCode.ORDER_NOT_FOUND));

        if(!order.getUser().getId().equals(user.getId())){
            throw new AppException(ErrorCode.ORDER_ACCESS_DENIED);
        }

        return orderMapper.toOrderResponseDTO(order);
    }

    @Override
    public OrderResponseDTO getOrderDetailByManager(String orderId) {
        validateOrderId(orderId);
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new AppException(ErrorCode.ORDER_NOT_FOUND));
        return orderMapper.toOrderResponseDTO(order);
    }

    @Override
    public Page<OrderSummaryResponseDTO> getAllOrder(String email, Pageable pageable, OrderGetAllRequestDTO requestDTO) {
        validateDateRange(requestDTO);
        Specification<Order> specification =
                OrderSpecification.hasEmail(email)
                        .and(OrderSpecification.hasOrderStatus(requestDTO.getStatus()))
                        .and(OrderSpecification.hasDate(requestDTO.getFromDate(), requestDTO.getToDate()))
                        .and(OrderSpecification.hasKeyword(requestDTO.getKeyword()));

        Page<Order> orders = orderRepository.findAll(specification, pageable);
        return orders.map(orderMapper :: toOrderSummaryResponseDTO);
    }

    @Override
    public Page<OrderSummaryResponseDTO> getAllOrderByManager(Pageable pageable, OrderGetAllRequestDTO requestDTO) {
        validateDateRange(requestDTO);
        Specification<Order> specification =
                OrderSpecification.hasUserId(requestDTO.getUserId())
                        .and(OrderSpecification.hasOrderStatus(requestDTO.getStatus()))
                        .and(OrderSpecification.hasDate(requestDTO.getFromDate(), requestDTO.getToDate()))
                        .and(OrderSpecification.hasKeyword(requestDTO.getKeyword()));

        Page<Order> orders = orderRepository.findAll(specification, pageable);
        return orders.map(orderMapper :: toOrderSummaryResponseDTO);
    }

    private boolean isValidTransition(OrderStatus oldStatus, OrderStatus newStatus) {
        return switch (oldStatus){
            case PENDING -> newStatus == OrderStatus.CONFIRMED || newStatus == OrderStatus.CANCELLED;
            case CONFIRMED -> newStatus == OrderStatus.SHIPPING || newStatus == OrderStatus.CANCELLED;
            case SHIPPING -> newStatus == OrderStatus.DELIVERED;
            case DELIVERED, CANCELLED -> false;
        };
    }

    @Override
    @Transactional
    public OrderResponseDTO updateOrderStatus(String orderId ,OrderStatus newStatus) {
        validateOrderId(orderId);
        Order order = orderRepository.findById(orderId)
                .orElseThrow(()->new AppException(ErrorCode.ORDER_NOT_FOUND));

        if (newStatus == null) throw new AppException(ErrorCode.INVALID_KEY);
        boolean valid = isValidTransition(order.getStatus(), newStatus);

        if(!valid){
            throw new AppException(ErrorCode.ORDER_INVALID_STATE);
        }

        order.setStatus(newStatus);
        if (newStatus == OrderStatus.CANCELLED) {
            restoreStock(order);   // Manager hủy đơn -> hoàn kho giống khi khách tự hủy
            cancelShipping(order); // và hủy luôn vận đơn đang chờ
        }
        syncShippingAndPayment(order, newStatus); // giữ vận đơn + thanh toán khớp với đơn

        return orderMapper.toOrderResponseDTO(orderRepository.save(order));
    }

    @Override
    public Page<OrderSummaryResponseDTO> getOrderHistory(String email, Pageable pageable) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(()->new AppException(ErrorCode.USER_NOT_EXISTED));

        Page<Order> orders = orderRepository.getAllByUserAndStatus(user, OrderStatus.DELIVERED, pageable);

        return orders.map(orderMapper::toOrderSummaryResponseDTO);
    }

    @Override
    @Transactional
    public List<OrderSummaryResponseDTO> updateOrderStatusBatch(OrderUpdateStatusBatchRequestDTO requestDTO) {
        if (requestDTO == null || requestDTO.getOrderIds() == null || requestDTO.getOrderIds().isEmpty()
                || requestDTO.getNewStatus() == null) {
            throw new AppException(ErrorCode.INVALID_KEY);
        }
        if (requestDTO.getOrderIds().stream().distinct().count() != requestDTO.getOrderIds().size()) {
            throw new AppException(ErrorCode.INVALID_KEY, "Danh sách đơn hàng bị trùng");
        }
        List<Order> orders = orderRepository.findAllByOrderIdIn(requestDTO.getOrderIds());

        if(orders.size() != requestDTO.getOrderIds().size()){
            throw new AppException(ErrorCode.ORDER_NOT_FOUND);
        }

        orders.forEach(order -> {
            boolean valid = isValidTransition(order.getStatus(), requestDTO.getNewStatus());
            if(!valid){
                throw new AppException(ErrorCode.ORDER_INVALID_STATE,
                        "Không thể chuyển trạng thái đơn hàng "+order.getOrderId()+" từ "+order.getStatus()+" sang "+ requestDTO.getNewStatus());
            }

            order.setStatus(requestDTO.getNewStatus());
            if (requestDTO.getNewStatus() == OrderStatus.CANCELLED) {
                restoreStock(order);   // hủy hàng loạt cũng hoàn kho; lỗi giữa chừng -> rollback toàn bộ
                cancelShipping(order);
            }
            syncShippingAndPayment(order, requestDTO.getNewStatus());
        });

        return orderRepository.saveAll(orders)
                .stream()
                .map(orderMapper::toOrderSummaryResponseDTO)
                .toList();
    }

    /**
     * Cộng lại tồn kho cho từng sản phẩm trong đơn khi Manager hủy đơn.
     * Khóa dòng sản phẩm (giống lúc đặt hàng) để không lệch kho khi có khách đang đặt cùng lúc.
     * Chỉ gọi khi đơn chuyển từ PENDING/CONFIRMED sang CANCELLED (isValidTransition đã đảm bảo),
     * nên mỗi đơn chỉ được hoàn kho một lần.
     */
    private void restoreStock(Order order) {
        order.getOrderDetails().forEach(detail -> {
            Product product = productRepository.findByIdForUpdate(detail.getProduct().getProductId())
                    .orElse(detail.getProduct());
            ProductVariant variant = detail.getVariant() == null ? null
                    : variantRepository.findByIdForUpdate(detail.getVariant().getVariantId()).orElse(null);
            if (variant != null) variant.updateStock(detail.getQuantity());
            // Biến thể đã ngừng bán không tính vào tồn kho của sản phẩm (= tổng biến thể đang bán)
            if (variant == null || Boolean.TRUE.equals(variant.getActive())) {
                product.updateStock(detail.getQuantity());
            }
        });
    }

    /**
     * Hủy vận đơn đi kèm khi đơn hàng bị hủy (khách hoặc Manager).
     * Đơn chỉ hủy được ở PENDING/CONFIRMED nên vận đơn lúc này vẫn PENDING -> chuyển sang CANCELLED.
     * Đơn chưa có vận đơn (tạo vận đơn lỗi) hoặc vận đơn đã ở trạng thái cuối thì bỏ qua.
     * Vận đơn là entity đang được quản lý trong cùng giao dịch nên không cần gọi save().
     */
    /**
     * Đồng bộ chiều Đơn hàng -> Vận đơn / Thanh toán khi Manager đổi trạng thái ở trang quản lý đơn
     * (chiều ngược lại Vận đơn -> Đơn nằm ở ShippingServiceImpl.syncOrderAfterShippingUpdate).
     *  - Đơn SHIPPING  : vận đơn PENDING -> SHIPPING. Đơn chưa có vận đơn thì không cho bắt đầu giao.
     *  - Đơn DELIVERED : vận đơn -> DELIVERED (tự ghi ngày giao thực tế);
     *                    thanh toán còn UNPAID (COD) -> xác nhận đã thu tiền và sinh hóa đơn.
     * Chạy trong cùng giao dịch với việc đổi trạng thái đơn: lỗi ở đây -> rollback cả việc đổi trạng thái.
     */
    private void syncShippingAndPayment(Order order, OrderStatus newStatus) {
        if (newStatus != OrderStatus.SHIPPING && newStatus != OrderStatus.DELIVERED) return;

        Shipping shipping = order.getShipping();
        if (shipping == null) {
            throw new AppException(ErrorCode.ORDER_INVALID_STATE,
                    "Đơn " + order.getOrderId() + " chưa có vận đơn, không thể chuyển sang " + newStatus);
        }

        if (newStatus == OrderStatus.SHIPPING && shipping.getStatus() == ShippingStatus.PENDING) {
            shipping.updateStatus(ShippingStatus.SHIPPING);
        }

        if (newStatus == OrderStatus.DELIVERED) {
            // Đơn đã qua SHIPPING nên vận đơn thường đang SHIPPING; dữ liệu cũ còn PENDING cũng được đưa về DELIVERED
            if (shipping.getStatus() == ShippingStatus.PENDING || shipping.getStatus() == ShippingStatus.SHIPPING) {
                shipping.updateStatus(ShippingStatus.DELIVERED);
            }
            Payment payment = order.getPayment();
            if (payment != null && payment.getStatus() == PaymentStatus.UNPAID) {
                paymentService.confirmPayment(payment.getPaymentId());
            }
        }
    }

    private void cancelShipping(Order order) {
        Shipping shipping = order.getShipping();
        if (shipping != null && shipping.canTransitionTo(ShippingStatus.CANCELLED)) {
            shipping.updateStatus(ShippingStatus.CANCELLED);
        }
    }

    @Override
    @Transactional
    public OrderResponseDTO buyNow(String email, OrderBuyNowRequestDTO req) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));
        if (req.getQuantity() == null || req.getQuantity() < 1)
            throw new AppException(ErrorCode.INVALID_QUANTITY);

        Product product = productRepository.findByIdForUpdate(req.getProductId())   // khoá dòng, chống bán lố
                .orElseThrow(() -> new AppException(ErrorCode.PRODUCT_NOT_FOUND));
        if (product.getStatus() == ProductStatus.INACTIVE) throw new AppException(ErrorCode.PRODUCT_DELETED);
        if (product.getStock() < req.getQuantity()) throw new AppException(ErrorCode.INSUFFICIENT_STOCK);
        ProductVariant chosen = req.getVariantId() == null ? null
                : variantRepository.findById(req.getVariantId())
                .filter(v -> v.getProduct().getProductId().equals(product.getProductId()))
                .orElseThrow(() -> new AppException(ErrorCode.VARIANT_NOT_FOUND));
        ProductVariant variant = lockVariant(product, chosen, req.getQuantity());

        Order order = Order.builder().orderId(generateOrderId()).user(user).build();
        OrderDetail detail = OrderDetail.builder()
                .product(product).variant(variant).variantName(variant != null ? variant.getName() : null)
                .quantity(req.getQuantity())
                .unitPrice(variant != null ? variant.getPrice() : product.getPrice()).build();
        detail.calculateSubtotal();
        order.addOrderDetail(detail);
        product.updateStock(-req.getQuantity());
        if (variant != null) variant.updateStock(-req.getQuantity());
        order.calculateTotal();

//        aiEvents.interaction(product.getProductId(), InteractionType.ORDER);
        return orderMapper.toOrderResponseDTO(orderRepository.save(order));
    }
}