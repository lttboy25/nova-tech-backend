package nhom11.nova.service;

import nhom11.nova.dto.receipt.ReceiptResponseDTO;
import nhom11.nova.entity.Order;

/**
 * nova
 * Author: Phi Hoàng
 * Date: 23/09/2026
 */
public interface ReceiptService {
    ReceiptResponseDTO generateReceipt(Order order, String note);
    ReceiptResponseDTO getReceiptById(String email, String orderId);
}
