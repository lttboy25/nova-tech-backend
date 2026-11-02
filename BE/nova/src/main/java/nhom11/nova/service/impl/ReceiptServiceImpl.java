package nhom11.nova.service.impl;

import lombok.RequiredArgsConstructor;
import nhom11.nova.dto.receipt.ReceiptGetAllRequestDTO;
import nhom11.nova.dto.receipt.ReceiptResponseDTO;
import nhom11.nova.entity.Order;
import nhom11.nova.entity.Receipt;
import nhom11.nova.entity.User;
import nhom11.nova.mapper.ReceiptMapper;
import nhom11.nova.repository.ReceiptRepository;
import nhom11.nova.repository.UserRepository;
import nhom11.nova.repository.specification.ReceiptSpecification;
import nhom11.nova.service.PDFService;
import nhom11.nova.service.ReceiptService;
import nhom11.nova.util.SecurityUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.UUID;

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
    private final UserRepository userRepository;
    private final PDFService pDFService;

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

    @Override
    public ReceiptResponseDTO getReceiptById(String email, String orderId) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(()-> new RuntimeException("Không tìm thấy user với email: "+ email));

        Receipt receipt = receiptRepository.findByPayment_Order_OrderId(orderId)
                .orElseThrow(()-> new RuntimeException("Không tìm thấy hóa đơn với orderId: "+ orderId));

        boolean isAuthor = receipt.getPayment().getOrder().getUser().getId().equals(user.getId());

        if(!isAuthor){
            throw new RuntimeException("Người dùng không được phép xem hóa đơn này!");
        }

        return receiptMapper.toReceiptResponseDTO(receipt);
    }

    @Override
    public Page<ReceiptResponseDTO> getAllReceipt(ReceiptGetAllRequestDTO requestDTO, Pageable pageable) {
        Specification<Receipt> specification =
                Specification.where(ReceiptSpecification.hasDate(requestDTO.getFromDate(), requestDTO.getToDate()));

        Page<Receipt> receipts = receiptRepository.findAll(specification, pageable);

        return receipts.map(receiptMapper::toReceiptResponseDTO);
    }

    @Override
    public byte[] printReceipt(String email, UUID receiptId) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(()-> new RuntimeException("Không tìm thấy user với email: "+ email));

        Receipt receipt = receiptRepository.findById(receiptId)
                .orElseThrow(()-> new RuntimeException("Không tìm thấy hóa đơn với id: "+ receiptId));

        boolean isAuthor = receipt.getPayment().getOrder().getUser().getId().equals(user.getId());

        if(!isAuthor && !SecurityUtils.isManager()){
            throw new RuntimeException("Người dùng không được phép thao tác trên hóa đơn này!");
        }

        return pDFService.generateReceiptPDF(receipt);
    }
}
