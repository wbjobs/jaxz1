package com.innovativeintelli.authandautherization.aspect;

import java.time.Instant;

import javax.servlet.http.HttpServletRequest;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import com.innovativeintelli.authandautherization.annotation.Auditable;
import com.innovativeintelli.authandautherization.model.AuditLog;
import com.innovativeintelli.authandautherization.model.AuditResult;
import com.innovativeintelli.authandautherization.payload.ApiResponse;
import com.innovativeintelli.authandautherization.payload.LoginRequest;
import com.innovativeintelli.authandautherization.payload.SignUpRequest;
import com.innovativeintelli.authandautherization.service.AuditLogService;

@Aspect
@Component
public class AuditLogAspect {

    private static final int MAX_MESSAGE_LENGTH = 500;

    @Autowired
    private AuditLogService auditLogService;

    @Around("@annotation(auditable)")
    public Object around(ProceedingJoinPoint joinPoint, Auditable auditable) throws Throwable {
        // Capture everything from the request thread up front (request may be recycled before the async save runs).
        String operator = resolveOperator(joinPoint.getArgs());
        String ipAddress = resolveIp();

        AuditResult result = AuditResult.SUCCESS;
        String message = null;
        try {
            Object returnValue = joinPoint.proceed();
            // These controllers signal business failures by returning a non-2xx ResponseEntity rather than throwing.
            if (returnValue instanceof ResponseEntity
                    && !((ResponseEntity<?>) returnValue).getStatusCode().is2xxSuccessful()) {
                result = AuditResult.FAILURE;
                message = buildFailureMessage((ResponseEntity<?>) returnValue);
            }
            return returnValue;
        } catch (Throwable throwable) {
            result = AuditResult.FAILURE;
            message = throwable.getMessage();
            throw throwable;
        } finally {
            AuditLog auditLog = new AuditLog(operator, auditable.value(), ipAddress,
                    Instant.now(), result, truncate(message));
            auditLogService.record(auditLog);
        }
    }

    private String resolveOperator(Object[] args) {
        if (args != null) {
            for (Object arg : args) {
                if (arg instanceof LoginRequest) {
                    return ((LoginRequest) arg).getUsernameOrEmail();
                }
                if (arg instanceof SignUpRequest) {
                    return ((SignUpRequest) arg).getUsername();
                }
            }
        }
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated()
                && !"anonymousUser".equals(authentication.getPrincipal())) {
            return authentication.getName();
        }
        return "anonymous";
    }

    private String resolveIp() {
        ServletRequestAttributes attributes =
                (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes == null) {
            return "unknown";
        }
        HttpServletRequest request = attributes.getRequest();
        String forwarded = request.getHeader("X-Forwarded-For");
        if (StringUtils.hasText(forwarded)) {
            return forwarded.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }

    private String buildFailureMessage(ResponseEntity<?> responseEntity) {
        String status = "status=" + responseEntity.getStatusCodeValue();
        Object body = responseEntity.getBody();
        if (body instanceof ApiResponse) {
            return status + ", " + ((ApiResponse) body).getMessage();
        }
        return status;
    }

    private String truncate(String message) {
        if (message == null) {
            return null;
        }
        return message.length() > MAX_MESSAGE_LENGTH ? message.substring(0, MAX_MESSAGE_LENGTH) : message;
    }
}
