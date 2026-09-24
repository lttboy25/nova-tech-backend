package nhom11.nova.auditlog.aspect;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import nhom11.nova.entity.AuditLog;
import nhom11.nova.enums.AuditAction;
import nhom11.nova.repository.AuditLogRepository;
import nhom11.nova.user.service.UserService;
import nhom11.nova.util.RequestUtils;

@Aspect
@Component
@RequiredArgsConstructor
public class AuditLogAspect {

    private final AuditLogRepository auditLogRepository;
    private final UserService userService;

    @Around("execution(* nhom11.nova..service.*.create*(..)) || " +
            "execution(* nhom11.nova..service.*.update*(..)) || " +
            "execution(* nhom11.nova..service.*.delete*(..)) || " +
            "execution(* nhom11.nova..service.*.remove*(..))")
    public Object logAllMutations(ProceedingJoinPoint joinPoint) throws Throwable {
        Object result = joinPoint.proceed();

        try {
            String methodName = joinPoint.getSignature().getName();
            String className = joinPoint.getTarget().getClass().getSimpleName();

            AuditLog log = AuditLog.builder()
                    .action(resolveAction(methodName))
                    .user(userService.getCurrentUser())
                    .entityName(className.replace("Service", ""))
                    .description(methodName + " executed")
                    .ipAddress(RequestUtils.getClientIp())
                    .build();

            auditLogRepository.save(log);
        } catch (Exception ex) {
            System.err.println("Failed to write audit log: " + ex.getMessage());
        }

        return result;
    }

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
