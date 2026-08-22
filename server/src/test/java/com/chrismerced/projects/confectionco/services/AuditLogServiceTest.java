package com.chrismerced.projects.confectionco.services;

import com.chrismerced.projects.confectionco.model.AuditEventType;
import com.chrismerced.projects.confectionco.model.AuditLog;
import com.chrismerced.projects.confectionco.model.AuditSeverity;
import com.chrismerced.projects.confectionco.repository.AuditLogRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuditLogServiceTest {

    @Mock AuditLogRepository auditLogRepository;

    private AuditLogService auditLogService;

    @BeforeEach
    void setUp() {
        auditLogService = new AuditLogService(auditLogRepository);
    }

    // --- record ---

    @Test
    void record_savesEntryWithGivenFields() {
        auditLogService.record(AuditEventType.STRIPE_REFUND_FAILED, AuditSeverity.ERROR,
                42L, "evt_123", "Refund failed for order 42", "card_declined");

        ArgumentCaptor<AuditLog> captor = ArgumentCaptor.forClass(AuditLog.class);
        verify(auditLogRepository).save(captor.capture());
        AuditLog saved = captor.getValue();
        assertEquals(AuditEventType.STRIPE_REFUND_FAILED, saved.getEventType());
        assertEquals(AuditSeverity.ERROR, saved.getSeverity());
        assertEquals(42L, saved.getOrderId());
        assertEquals("evt_123", saved.getStripeEventId());
        assertEquals("Refund failed for order 42", saved.getMessage());
        assertEquals("card_declined", saved.getDetail());
    }

    @Test
    void record_repositoryThrows_doesNotPropagate() {
        when(auditLogRepository.save(any())).thenThrow(new RuntimeException("db unavailable"));

        assertDoesNotThrow(() -> auditLogService.record(
                AuditEventType.ORDER_SUBMISSION_FAILED, AuditSeverity.ERROR,
                null, null, "Order submission failed", "boom"));
    }

    // --- getRecent ---

    @Test
    void getRecent_boundsLimitAtUpperCap() {
        when(auditLogRepository.findAllByOrderByCreatedAtDesc(any(Pageable.class))).thenReturn(List.of());

        auditLogService.getRecent(10_000);

        ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
        verify(auditLogRepository).findAllByOrderByCreatedAtDesc(captor.capture());
        assertEquals(PageRequest.of(0, 500), captor.getValue());
    }

    @Test
    void getRecent_boundsLimitAtLowerFloor() {
        when(auditLogRepository.findAllByOrderByCreatedAtDesc(any(Pageable.class))).thenReturn(List.of());

        auditLogService.getRecent(0);

        ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
        verify(auditLogRepository).findAllByOrderByCreatedAtDesc(captor.capture());
        assertEquals(PageRequest.of(0, 1), captor.getValue());
    }
}
