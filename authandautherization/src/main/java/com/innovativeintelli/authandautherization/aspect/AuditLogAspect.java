package com.innovativeintelli.authandautherization.aspect;

import com.innovativeintelli.authandautherization.annotation.Auditable;
import com.innovativeintelli.authandautherization.model.audit.AuditLog;
import com.innovativeintelli.authandautherization.model.audit.OperationType;
import com.innovativeintelli.authandautherization.payload.ApiResponse;
import com.innovativeintelli.authandautherization.payload.JwtAuthenticationResponse;
import com.innovativeintelli.authandautherization.payload.LoginRequest;
import com.innovativeintelli.authandautherization.payload.SignUpRequest;
import com.innovativeintelli.authandautherization.security.UserPrincipal;
import com.innovativeintelli.authandautherization.service.AuditLogService;
import com.innovativeintelli.authandautherization.util.IpAddressUtil;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import java.time.Instant;

@Aspect
@Component
public class AuditLogAspect {

    private static final Logger logger = LoggerFactory.getLogger(AuditLogAspect.class);

    @Autowired
    private AuditLogService auditLogService;

    @Around("@annotation(auditable)")
    public Object auditAround(ProceedingJoinPoint joinPoint, Auditable auditable) throws Throwable {
        OperationType opType = auditable.operationType();
        String operator = extractOperator(opType, joinPoint.getArgs());
        String ipAddress = "";
        HttpServletRequest request = getCurrentRequest();
        if (request != null) {
            ipAddress = IpAddressUtil.getClientIp(request);
        }

        Instant operationTime = Instant.now();
        String resultStatus;
        String resultDescription;
        Object result;

        try {
            result = joinPoint.proceed();
            String[] resultInfo = determineResult(result);
            resultStatus = resultInfo[0];
            resultDescription = resultInfo[1];
        } catch (Throwable ex) {
            resultStatus = "FAILURE";
            resultDescription = ex.getClass().getSimpleName() + ": " + ex.getMessage();
            saveAuditLog(opType, operator, ipAddress, operationTime,
                    resultStatus, resultDescription, auditable.description());
            throw ex;
        }

        saveAuditLog(opType, operator, ipAddress, operationTime,
                resultStatus, resultDescription, auditable.description());
        return result;
    }

    private String extractOperator(OperationType type, Object[] args) {
        switch (type) {
            case LOGIN:
                for (Object arg : args) {
                    if (arg instanceof LoginRequest) {
                        return ((LoginRequest) arg).getUsernameOrEmail();
                    }
                }
                return "unknown";
            case REGISTER:
                for (Object arg : args) {
                    if (arg instanceof SignUpRequest) {
                        return ((SignUpRequest) arg).getUsername();
                    }
                }
                return "unknown";
            case TOKEN_VALIDATE:
            case INFO_MODIFY:
                return extractFromSecurityContext().orElse("anonymous");
            default:
                return "unknown";
        }
    }

    private java.util.Optional<String> extractFromSecurityContext() {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication != null && authentication.getPrincipal() instanceof UserPrincipal) {
                return java.util.Optional.of(((UserPrincipal) authentication.getPrincipal()).getUsername());
            }
            if (authentication != null && authentication.getPrincipal() instanceof org.springframework.security.core.userdetails.UserDetails) {
                return java.util.Optional.of(((org.springframework.security.core.userdetails.UserDetails) authentication.getPrincipal()).getUsername());
            }
        } catch (Exception e) {
            logger.debug("Failed to extract operator from SecurityContext: {}", e.getMessage());
        }
        return java.util.Optional.empty();
    }

    private String[] determineResult(Object returnValue) {
        if (returnValue instanceof ResponseEntity) {
            ResponseEntity<?> response = (ResponseEntity<?>) returnValue;
            Object body = response.getBody();

            if (body instanceof ApiResponse) {
                ApiResponse apiResp = (ApiResponse) body;
                String status = Boolean.TRUE.equals(apiResp.getSuccess()) ? "SUCCESS" : "FAILURE";
                return new String[]{status, apiResp.getMessage()};
            }
            if (body instanceof JwtAuthenticationResponse) {
                return new String[]{"SUCCESS", "JWT token issued"};
            }
            int statusCode = response.getStatusCodeValue();
            if (statusCode >= 200 && statusCode < 300) {
                return new String[]{"SUCCESS", ""};
            }
            return new String[]{"FAILURE", "HTTP " + statusCode};
        }
        return new String[]{"SUCCESS", ""};
    }

    private HttpServletRequest getCurrentRequest() {
        try {
            ServletRequestAttributes attrs = (ServletRequestAttributes)
                    RequestContextHolder.getRequestAttributes();
            return attrs != null ? attrs.getRequest() : null;
        } catch (Exception e) {
            logger.debug("Failed to get current HTTP request: {}", e.getMessage());
            return null;
        }
    }

    private void saveAuditLog(OperationType opType, String operator, String ipAddress,
                              Instant operationTime, String resultStatus,
                              String resultDescription, String annotationDescription) {
        try {
            AuditLog auditLog = new AuditLog();
            auditLog.setOperator(operator);
            auditLog.setOperationType(opType);
            auditLog.setIpAddress(ipAddress);
            auditLog.setOperationTime(operationTime);
            auditLog.setResult(resultStatus);
            String fullDesc = (annotationDescription == null || annotationDescription.isEmpty())
                    ? resultDescription
                    : annotationDescription + " | " + resultDescription;
            auditLog.setDescription(fullDesc);
            auditLogService.saveAsync(auditLog);
        } catch (Exception e) {
            logger.error("Failed to submit audit log task: {}", e.getMessage(), e);
        }
    }
}
