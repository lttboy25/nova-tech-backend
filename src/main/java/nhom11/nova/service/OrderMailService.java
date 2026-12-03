package nhom11.nova.service;

import nhom11.nova.entity.Payment;

public interface OrderMailService {
    void sendOrderConfirmation(String orderId, Payment payment);

    void sendRefundNotice(String orderId, Payment payment);
}
