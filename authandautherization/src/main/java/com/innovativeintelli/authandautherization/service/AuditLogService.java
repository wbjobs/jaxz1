package com.innovativeintelli.authandautherization.service;

import com.innovativeintelli.authandautherization.model.audit.AuditLog;
import com.innovativeintelli.authandautherization.repository.AuditLogRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class AuditLogService {

    private static final Logger logger = LoggerFactory.getLogger(AuditLogService.class);

    @Autowired
    private AuditLogRepository auditLogRepository;

    @Async("auditLogExecutor")
    public void saveAsync(AuditLog auditLog) {
        try {
            auditLogRepository.save(auditLog);
        } catch (Exception e) {
            logger.error("Failed to persist audit log: {}", e.getMessage(), e);
        }
    }
}
