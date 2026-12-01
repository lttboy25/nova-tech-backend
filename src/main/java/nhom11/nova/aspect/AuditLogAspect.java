package nhom11.nova.aspect;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import nhom11.nova.entity.AuditLog;
import nhom11.nova.enums.AuditAction;
import nhom11.nova.repository.AuditLogRepository;
import nhom11.nova.service.impl.UserServiceImpl;
import nhom11.nova.util.RequestUtils;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

@Aspect
@Component
@RequiredArgsConstructor
@Slf4j
public class AuditLogAspect {
    private final AuditLogRepository auditLogRepository;
    private final UserServiceImpl userService;

    @Around("execution(* nhom11.nova..service.*.create*(..)) || " +
            "execution(* nhom11.nova..service.*.update*(..)) || " +
            "execution(* nhom11.nova..service.*.delete*(..)) || " +
            "execution(* nhom11.nova..service.*.remove*(..)) || " +
            "execution(* nhom11.nova..service.*.cancel*(..))")   // hủy đơn hàng (OrderService.cancelOrder)
    public Object logAllMutations(ProceedingJoinPoint joinPoint) throws Throwable {
        // Nếu service ném AppException thì dừng ở đây -> không ghi log cho thao tác thất bại
        Object result = joinPoint.proceed();

        try {
            String methodName = joinPoint.getSignature().getName();
            String className = joinPoint.getTarget().getClass().getSimpleName();

            AuditLog auditLog = AuditLog.builder()
                    .action(resolveAction(methodName))
                    .user(userService.getCurrentUser())
                    // "CategoryServiceImpl" -> "Category"
                    .entityName(className.replace("ServiceImpl", "").replace("Service", ""))
                    .description(describe(methodName, joinPoint.getArgs()))
                    .ipAddress(RequestUtils.getClientIp())
                    .build();

            auditLogRepository.save(auditLog);
        } catch (Exception ex) {
            log.warn("Failed to write audit log: {}", ex.getMessage());
        }

        return result;
    }

    // Hủy đơn: ghi rõ mã đơn để tra cứu; các thao tác khác giữ mô tả như cũ
    private String describe(String methodName, Object[] args) {
        if (methodName.equals("cancelOrder") && args != null && args.length >= 2) {
            return "cancelOrder executed: " + args[1];
        }
        return methodName + " executed";
    }

    // cancel* không có AuditAction riêng -> xếp vào UPDATE (đổi trạng thái đơn sang CANCELLED)
    private AuditAction resolveAction(String methodName) {
        String lower = methodName.toLowerCase();
        if (lower.startsWith("create"))
            return AuditAction.CREATE;
        if (lower.startsWith("update"))
            return AuditAction.UPDATE;
        if (lower.startsWith("delete") || lower.startsWith("remove"))
            return AuditAction.DELETE;
        return AuditAction.UPDATE;
    }
}
