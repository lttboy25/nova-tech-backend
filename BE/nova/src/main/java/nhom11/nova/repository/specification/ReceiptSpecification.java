package nhom11.nova.repository.specification;

import nhom11.nova.entity.Order;
import nhom11.nova.entity.Receipt;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * nova
 * Author: Phi Hoàng
 * Date: 23/09/2026
 */
public class ReceiptSpecification {
    public static Specification<Receipt> hasDate(LocalDate fromDate, LocalDate toDate){
        return (root, query, criteriaBuilder) -> {
            if(fromDate == null || toDate == null) return criteriaBuilder.conjunction();

            LocalDateTime from = fromDate.atStartOfDay();
            LocalDateTime to = toDate.plusDays(1).atStartOfDay();

            return criteriaBuilder.and(
                    criteriaBuilder.greaterThanOrEqualTo(root.get("payment").get("paymentDate"),from),
                    criteriaBuilder.lessThan(root.get("payment").get("paymentDate"), to));
        };
    }
}
