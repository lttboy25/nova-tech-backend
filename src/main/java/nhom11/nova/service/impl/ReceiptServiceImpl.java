package nhom11.nova.service.impl;

import lombok.RequiredArgsConstructor;
import nhom11.nova.dto.receipt.ReceiptResponseDTO;
import nhom11.nova.entity.Order;
import nhom11.nova.entity.Payment;
import nhom11.nova.entity.Receipt;
import nhom11.nova.exception.AppException;
import nhom11.nova.exception.ErrorCode;
import nhom11.nova.repository.ReceiptRepository;
import nhom11.nova.service.ReceiptService;
import nhom11.nova.util.SecurityUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class ReceiptServiceImpl implements ReceiptService {
    private final ReceiptRepository receiptRepository;

    @Override
    @Transactional(readOnly = true)
    public ReceiptResponseDTO getByOrderId(String orderId) {
        Receipt receipt = receiptRepository.findByPayment_Order_OrderId(orderId)
                .orElseThrow(() -> new AppException(ErrorCode.RECEIPT_NOT_FOUND));
        Order order = receipt.getPayment().getOrder();
        if (!SecurityUtils.isManager() && !order.getUser().getId().equals(SecurityUtils.getCurrentUserId())) {
            throw new AppException(ErrorCode.ORDER_ACCESS_DENIED);
        }
        return toDto(receipt);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ReceiptResponseDTO> getAll(LocalDate fromDate, LocalDate toDate, Pageable pageable) {
        if (fromDate != null && toDate != null && fromDate.isAfter(toDate)) {
            throw new AppException(ErrorCode.INVALID_DATE_RANGE);
        }
        Specification<Receipt> spec = (root, query, cb) -> {
            var payment = root.join("payment");
            var date = payment.<java.time.LocalDateTime>get("paymentDate");
            var predicate = cb.conjunction();
            if (fromDate != null) predicate = cb.and(predicate, cb.greaterThanOrEqualTo(date, fromDate.atStartOfDay()));
            if (toDate != null) predicate = cb.and(predicate, cb.lessThan(date, toDate.plusDays(1).atStartOfDay()));
            return predicate;
        };
        return receiptRepository.findAll(spec, pageable).map(this::toDto);
    }

    private ReceiptResponseDTO toDto(Receipt receipt) {
        Payment payment = receipt.getPayment();
        Order order = payment.getOrder();
        return ReceiptResponseDTO.builder()
                .receiptId(receipt.getReceiptId())
                .amount(receipt.getAmount())
                .note(receipt.getNote())
                .paymentId(payment.getPaymentId())
                .paymentDate(payment.getPaymentDate())
                .paymentMethod(payment.getPaymentMethod())
                .status(payment.getStatus())
                .refundDate(payment.getRefundDate())
                .orderId(order.getOrderId())
                .customerName(order.getUser().getFullName())
                .customerEmail(order.getUser().getEmail())
                .build();
    }
}
