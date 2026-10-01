package nhom11.nova.repository.specification;

import jakarta.persistence.criteria.Predicate;
import nhom11.nova.entity.AuditLog;
import nhom11.nova.enums.AuditAction;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class AuditLogSpecification {
    public static Specification<AuditLog> filterBy(
            UUID userId, AuditAction action, LocalDateTime from, LocalDateTime to) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (userId != null)
                predicates.add(cb.equal(root.get("user").get("id"), userId));
            if (action != null)
                predicates.add(cb.equal(root.get("action"), action));
            if (from != null)
                predicates.add(cb.greaterThanOrEqualTo(root.get("createdAt"), from));
            if (to != null)
                predicates.add(cb.lessThanOrEqualTo(root.get("createdAt"), to));
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}