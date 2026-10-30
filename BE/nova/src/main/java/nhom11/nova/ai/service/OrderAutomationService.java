package nhom11.nova.ai.service;

import lombok.RequiredArgsConstructor;
import nhom11.nova.ai.document.OrderDraft;
import nhom11.nova.dto.PaymentCreateRequest;
import nhom11.nova.dto.ShippingCreateRequest;
import nhom11.nova.dto.ShippingFeeRequest;
import nhom11.nova.dto.order.OrderBuyNowRequestDTO;
import nhom11.nova.dto.order.OrderResponseDTO;
import nhom11.nova.dto.response.PaymentResponse;
import nhom11.nova.entity.Product;
import nhom11.nova.entity.User;
import nhom11.nova.enums.PaymentMethod;
import nhom11.nova.enums.ProductStatus;
import nhom11.nova.exception.AppException;
import nhom11.nova.exception.ErrorCode;
import nhom11.nova.repository.ProductRepository;
import nhom11.nova.repository.UserRepository;
import nhom11.nova.service.OrderService;
import nhom11.nova.service.PaymentService;
import nhom11.nova.service.ShippingService;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;

@Service
@RequiredArgsConstructor
public class OrderAutomationService {
    private static final int MAX_QTY = 20;
    private final MongoTemplate mongo;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final ShippingService shippingService;
    private final OrderService orderService;
    private final PaymentService paymentService;

    @Transactional(readOnly = true)
    public Map<String, Object> prepareDraft(String email, String productId, int quantity,
                                            String paymentMethod, AtomicReference<OrderDraft> holder) {
        if (quantity < 1 || quantity > MAX_QTY)
            return err("INVALID_QUANTITY", "Số lượng phải từ 1 đến " + MAX_QTY);
        UUID pid;
        try {
            pid = UUID.fromString(productId);
        }
        catch (IllegalArgumentException e) {
            return err("INVALID_PRODUCT_ID", "Hãy dùng productId từ searchProducts");
        }

        Product p = productRepository.findById(pid).orElse(null);
        if (p == null || p.getStatus() == ProductStatus.INACTIVE)
            return err("PRODUCT_UNAVAILABLE", "Sản phẩm không còn bán");
        if (p.getStock() == null || p.getStock() < quantity)
            return Map.of("error", "OUT_OF_STOCK", "available", p.getStock() == null ? 0 : p.getStock());

        User u = userRepository.findByEmail(email)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));
        List<String> missing = new ArrayList<>();
        if (isBlank(u.getFullName())) missing.add("họ tên");
        if (isBlank(u.getPhone())) missing.add("số điện thoại");
        if (isBlank(u.getAddress())) missing.add("địa chỉ giao hàng");
        if (!missing.isEmpty())
            return Map.of("error", "MISSING_SHIPPING_INFO", "missing", missing,
                    "hint", "Bảo khách cập nhật Hồ sơ cá nhân rồi nhờ đặt lại");

        PaymentMethod pm = "CREDIT_CARD".equalsIgnoreCase(paymentMethod) ? PaymentMethod.CREDIT_CARD : PaymentMethod.CASH;
        BigDecimal fee = shippingService.previewShippingFee(new ShippingFeeRequest(u.getAddress(), "STANDARD"));

        // mỗi user chỉ giữ 1 đơn nháp đang chờ
        mongo.updateMulti(Query.query(Criteria.where("userId").is(u.getId().toString()).and("status").is("PENDING")),
                Update.update("status", "CANCELLED"), OrderDraft.class);

        OrderDraft d = new OrderDraft();
        d.setUserId(u.getId().toString());
        d.setProductId(pid); d.setProductName(p.getName()); d.setQuantity(quantity);
        d.setUnitPrice(p.getPrice()); d.setSubtotal(p.getPrice().multiply(BigDecimal.valueOf(quantity)));
        d.setShippingFee(fee); d.setShippingMethod("STANDARD"); d.setPaymentMethod(pm);
        d.setRecipientName(u.getFullName()); d.setRecipientPhone(u.getPhone()); d.setShippingAddress(u.getAddress());
        d.setStatus("PENDING");
        mongo.save(d);
        holder.set(d);

        return Map.<String, Object>of("draftId", d.getId(), "product", p.getName(), "quantity", quantity,
                "subtotal", d.getSubtotal(), "shippingFee", fee, "paymentMethod", pm.name(),
                "recipient", d.getRecipientName(), "address", d.getShippingAddress(),
                "nextStep", "Tóm tắt đơn cho khách và nhắc bấm nút Xác nhận trên màn hình. Bạn không thể tự đặt hàng.");
    }

    @Transactional   // toàn bộ phần MySQL thành 1 giao dịch: lỗi ở bước nào cũng rollback hết
    public OrderResponseDTO confirm(String draftId, String email, UUID userId) {
        OrderDraft d = mongo.findAndModify(      // "chiếm" nguyên tử: chống bấm đúp, gọi song song
                Query.query(Criteria.where("_id").is(draftId).and("userId").is(userId.toString()).and("status").is("PENDING")),
                Update.update("status", "CONFIRMING"),
                FindAndModifyOptions.options().returnNew(true), OrderDraft.class);
        if (d == null) throw new AppException(ErrorCode.AI_DRAFT_NOT_FOUND);

        try {
            Product p = productRepository.findById(d.getProductId())
                    .orElseThrow(() -> new AppException(ErrorCode.PRODUCT_NOT_FOUND));
            if (p.getPrice().compareTo(d.getUnitPrice()) != 0) throw new AppException(ErrorCode.AI_DRAFT_STALE);

            OrderResponseDTO order = orderService.buyNow(email, new OrderBuyNowRequestDTO(d.getProductId(), d.getQuantity()));
            PaymentResponse pay = paymentService.createPayment(PaymentCreateRequest.builder()
                    .orderId(order.getOrderId()).paymentMethod(d.getPaymentMethod()).build());
            if (d.getPaymentMethod() == PaymentMethod.CREDIT_CARD) paymentService.processPayment(pay.getPaymentId());
            shippingService.createShipping(ShippingCreateRequest.builder().orderId(order.getOrderId())
                    .recipientName(d.getRecipientName()).recipientPhone(d.getRecipientPhone())
                    .shippingAddress(d.getShippingAddress()).shippingMethod(d.getShippingMethod()).build());

            setStatus(draftId, "CONFIRMED");
            return order;
        } catch (RuntimeException ex) {
            boolean stale = ex instanceof AppException ae && ae.getErrorCode() == ErrorCode.AI_DRAFT_STALE;
            setStatus(draftId, stale ? "CANCELLED" : "PENDING");   // Mongo nằm ngoài tx MySQL nên hoàn tác thủ công
            throw ex;
        }
    }

    public void cancelDraft(String draftId, UUID userId) {
        mongo.updateFirst(Query.query(Criteria.where("_id").is(draftId)
                        .and("userId").is(userId.toString()).and("status").is("PENDING")),
                Update.update("status", "CANCELLED"), OrderDraft.class);
    }

    private void setStatus(String id, String s) {
        mongo.updateFirst(Query.query(Criteria.where("_id").is(id)), Update.update("status", s), OrderDraft.class);
    }
    private static Map<String, Object> err(String code, String msg) { return Map.of("error", code, "message", msg); }
    private static boolean isBlank(String s) { return s == null || s.isBlank(); }
}
