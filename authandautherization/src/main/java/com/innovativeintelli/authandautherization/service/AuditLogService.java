package com.innovativeintelli.authandautherization.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import com.innovativeintelli.authandautherization.model.AuditLog;
import com.innovativeintelli.authandautherization.repository.AuditLogRepository;

@Service
public class AuditLogService {

    private static final Logger logger = LoggerFactory.getLogger(AuditLogService.class);

    @Autowired
    private AuditLogRepository auditLogRepository;

    @Async("auditLogExecutor")
    public void record(AuditLog auditLog) {
        try {
            auditLogRepository.save(auditLog);
        } catch (Exception e) {
            // Swallow: a logging failure must never affect the business request.
            logger.error("Failed to persist audit log for operator={}, type={}",
                    auditLog.getOperator(), auditLog.getOperationType(), e);
        }
    }
}
