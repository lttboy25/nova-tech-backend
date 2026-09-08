package nhom11.nova.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

/**
 * nova
 * Author: Phi Hoàng
 * Date: 08/09/2026
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder

@Entity
@Table(name = "receipts")
public class Receipt {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID receiptId;
    private Double amount;
    private String note;
//    private Payment payment;
}
