package nhom11.nova.controller;

import lombok.RequiredArgsConstructor;
import nhom11.nova.dto.receipt.ReceiptGetAllRequestDTO;
import nhom11.nova.service.ReceiptService;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.UUID;

/**
 * nova
 * Author: Phi Hoàng
 * Date: 23/09/2026
 */
@RestController
@RequestMapping("/api/v1/receipts")
@RequiredArgsConstructor
public class ReceiptController {
    private final ReceiptService receiptService;

    @GetMapping
    public ResponseEntity<?> getReceiptById(Principal principal, @RequestParam String orderId){
        String email = principal.getName();
        return ResponseEntity.ok(receiptService.getReceiptById(email, orderId));
    }

    @GetMapping("/admin")
    @PreAuthorize("hasRole('ROLE_MANAGER')")
    public ResponseEntity<?> getAllReceipt(@ModelAttribute ReceiptGetAllRequestDTO requestDTO, Pageable pageable){
        return ResponseEntity.ok(receiptService.getAllReceipt(requestDTO, pageable));
    }

    @GetMapping("/{receiptId}/pdf")
    public ResponseEntity<?> printReceipt(Principal principal, @PathVariable UUID receiptId){
        String email = principal.getName();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"receipt-" + receiptId + ".pdf\"")
                .contentType(MediaType.APPLICATION_PDF)
                .body(receiptService.printReceipt(email, receiptId));
    }
}
