package nhom11.nova.service.impl;

import lombok.RequiredArgsConstructor;
import nhom11.nova.dto.receipt.ReceiptResponseDTO;
import nhom11.nova.entity.Order;
import nhom11.nova.entity.Receipt;
import nhom11.nova.mapper.ReceiptMapper;
import nhom11.nova.repository.ReceiptRepository;
import nhom11.nova.service.ReceiptService;
import org.springframework.stereotype.Service;

/**
 * nova
 * Author: Phi Hoàng
 * Date: 23/09/2026
 */
@Service
@RequiredArgsConstructor
public class ReceiptServiceImpl implements ReceiptService {
    private final ReceiptMapper receiptMapper;
    private final ReceiptRepository receiptRepository;

    @Override
    public ReceiptResponseDTO generateReceipt(Order order, String note) {
        Receipt receipt = Receipt.builder()
                .amount(order.getTotalAmount())
                .payment(order.getPayment())
                .note(note)
                .build();

        receiptRepository.save(receipt);

        return receiptMapper.toReceiptResponseDTO(receipt);
    }
}
