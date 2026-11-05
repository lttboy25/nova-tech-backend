package nhom11.nova.dto.order;

import lombok.*;
import nhom11.nova.entity.User;
import nhom11.nova.enums.OrderStatus;

import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.util.UUID;

/**
 * nova
 * Author: Phi Hoàng
 * Date: 21/09/2026
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class OrderGetAllRequestDTO {
    private OrderStatus status;
    private UUID userId;
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate fromDate;
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate toDate;
    // Tìm theo mã đơn hoặc tên/email khách (màn quản lý đơn hàng)
    private String keyword;
}
