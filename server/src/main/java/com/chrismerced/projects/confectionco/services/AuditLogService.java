package com.chrismerced.projects.confectionco.services;

import java.util.List;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.chrismerced.projects.confectionco.dtos.AuditLogDTO;
import com.chrismerced.projects.confectionco.model.AuditEventType;
import com.chrismerced.projects.confectionco.model.AuditLog;
import com.chrismerced.projects.confectionco.model.AuditSeverity;
import com.chrismerced.projects.confectionco.repository.AuditLogRepository;

@Service
public class AuditLogService {

    private static final Logger log = LoggerFactory.getLogger(AuditLogService.class);

    private final AuditLogRepository auditLogRepository;

    AuditLogService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    /**
     * Records an audit entry. Runs in its own transaction (REQUIRES_NEW) so the entry
     * survives even when called from a transaction that is about to roll back — several
     * call sites (order submission failures, refund failures) are exactly that case.
     * Never throws: a failure to write the audit log must never break the calling flow.
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void record(AuditEventType eventType, AuditSeverity severity, Long orderId,
            String stripeEventId, String message, String detail) {
        try {
            AuditLog entry = new AuditLog();
            entry.setEventType(eventType);
            entry.setSeverity(severity);
            entry.setOrderId(orderId);
            entry.setStripeEventId(stripeEventId);
            entry.setMessage(message);
            entry.setDetail(detail);
            auditLogRepository.save(entry);
        } catch (Exception e) {
            log.error("Failed to record audit log entry [{} / {}]: {}", eventType, message, e.getMessage(), e);
        }
    }

    @Transactional(readOnly = true)
    public List<AuditLogDTO> getRecent(int limit) {
        int bounded = Math.max(1, Math.min(limit, 500));
        return auditLogRepository.findAllByOrderByCreatedAtDesc(PageRequest.of(0, bounded))
                .stream()
                .map(AuditLogDTO::new)
                .collect(Collectors.toList());
    }
}
