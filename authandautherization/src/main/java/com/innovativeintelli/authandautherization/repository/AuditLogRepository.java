package com.innovativeintelli.authandautherization.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.innovativeintelli.authandautherization.model.AuditLog;

public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {
}
