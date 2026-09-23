package nhom11.nova.controller;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import nhom11.nova.dto.receipt.ReceiptGetAllRequestDTO;
import nhom11.nova.entity.Order;
import nhom11.nova.service.ReceiptService;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

/**
 * nova
 * Author: Phi Hoàng
 * Date: 23/09/2026
 */
@RestController
@RequestMapping("/api/v1/receipt")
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
    public ResponseEntity<?> getAllReceipt(@RequestBody ReceiptGetAllRequestDTO requestDTO, Pageable pageable){
        return ResponseEntity.ok(receiptService.getAllReceipt(requestDTO, pageable));
    }
}
