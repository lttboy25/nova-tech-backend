package nhom11.nova.dto.receipt;

import lombok.*;

import java.time.LocalDate;

/**
 * nova
 * Author: Phi Hoàng
 * Date: 23/09/2026
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ReceiptGetAllRequestDTO {
    private LocalDate fromDate;
    private LocalDate toDate;
}
