package nhom11.nova.service;

import nhom11.nova.dto.receipt.ReceiptGetAllRequestDTO;
import nhom11.nova.dto.receipt.ReceiptResponseDTO;
import nhom11.nova.entity.Order;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

/**
 * nova
 * Author: Phi Hoàng
 * Date: 23/09/2026
 */
public interface ReceiptService {
    ReceiptResponseDTO generateReceipt(Order order, String note);
    ReceiptResponseDTO getReceiptById(String email, String orderId);
    Page<ReceiptResponseDTO> getAllReceipt(ReceiptGetAllRequestDTO requestDTO, Pageable pageable);
    byte[] printReceipt(String email, UUID receiptId);
}
