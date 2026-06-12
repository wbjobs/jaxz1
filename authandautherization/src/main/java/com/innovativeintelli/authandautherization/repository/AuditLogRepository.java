package com.innovativeintelli.authandautherization.repository;

import com.innovativeintelli.authandautherization.model.audit.AuditLog;
import com.innovativeintelli.authandautherization.model.audit.OperationType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {

    List<AuditLog> findByOperatorOrderByOperationTimeDesc(String operator);

    List<AuditLog> findByOperationTypeOrderByOperationTimeDesc(OperationType operationType);

    Page<AuditLog> findAllByOrderByOperationTimeDesc(Pageable pageable);
}
