package nhom11.nova.service;

import nhom11.nova.dto.receipt.ReceiptResponseDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.time.LocalDate;

public interface ReceiptService {
    ReceiptResponseDTO getByOrderId(String orderId);
    Page<ReceiptResponseDTO> getAll(LocalDate fromDate, LocalDate toDate, Pageable pageable);
}
