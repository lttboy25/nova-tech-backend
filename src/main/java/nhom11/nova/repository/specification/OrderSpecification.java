package nhom11.nova.repository.specification;

import nhom11.nova.entity.Order;
import nhom11.nova.enums.OrderStatus;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * nova
 * Author: Phi Hoàng
 * Date: 21/09/2026
 */
public class OrderSpecification {
    public static Specification<Order> hasOrderStatus(OrderStatus status){
        return((root, query, criteriaBuilder) -> {
           if(status == null) return criteriaBuilder.conjunction();

           return criteriaBuilder.equal(root.get("status"),status);
        });
    }

    public static Specification<Order> hasEmail(String email){
        return (root, query, criteriaBuilder) ->
           criteriaBuilder.equal(root.get("user").get("email"), email);
    }

    public static Specification<Order> hasUserId(UUID userId){
        return (root, query, criteriaBuilder) ->{
            if (userId == null) return criteriaBuilder.conjunction();

            return criteriaBuilder.equal(root.get("user").get("id"), userId);
        };
    }

    public static Specification<Order> hasDate(LocalDate fromDate, LocalDate toDate){
        return (root, query, criteriaBuilder) -> {
          if(fromDate == null || toDate == null) return criteriaBuilder.conjunction();

          LocalDateTime from = fromDate.atStartOfDay();
          LocalDateTime to = toDate.plusDays(1).atStartOfDay();

          return criteriaBuilder.and(
                  criteriaBuilder.greaterThanOrEqualTo(root.get("orderDate"),from),
                  criteriaBuilder.lessThan(root.get("orderDate"), to));
        };
    }

    public static Specification<Order> hasKeyword(String keyword){
        return (root, query, criteriaBuilder) -> {
            if (keyword == null || keyword.isBlank()) return criteriaBuilder.conjunction();
            String like = "%" + keyword.trim().toLowerCase() + "%";
            return criteriaBuilder.or(
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("orderId")), like),
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("user").get("fullName")), like),
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("user").get("email")), like));
        };
    }
}
