package com.chrismerced.projects.confectionco.dtos;

import java.time.OffsetDateTime;

import com.chrismerced.projects.confectionco.model.AuditLog;

public class AuditLogDTO {

    private Long id;
    private String eventType;
    private String severity;
    private Long orderId;
    private String stripeEventId;
    private String message;
    private String detail;
    private OffsetDateTime createdAt;

    public AuditLogDTO(AuditLog entry) {
        this.id = entry.getId();
        this.eventType = entry.getEventType().name();
        this.severity = entry.getSeverity().name();
        this.orderId = entry.getOrderId();
        this.stripeEventId = entry.getStripeEventId();
        this.message = entry.getMessage();
        this.detail = entry.getDetail();
        this.createdAt = entry.getCreatedAt();
    }

    public Long getId() { return id; }
    public String getEventType() { return eventType; }
    public String getSeverity() { return severity; }
    public Long getOrderId() { return orderId; }
    public String getStripeEventId() { return stripeEventId; }
    public String getMessage() { return message; }
    public String getDetail() { return detail; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
}
