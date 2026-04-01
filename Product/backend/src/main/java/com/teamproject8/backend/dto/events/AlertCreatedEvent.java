package com.teamproject8.backend.dto.events;

import com.teamproject8.backend.models.enums.AlertStatus;
import java.time.LocalDateTime;

/**
 * Payload for SSE when a customer creates a service request (alert).
 */
public record AlertCreatedEvent(
    String eventName,
    Long id,
    Integer tableNumber,
    String description,
    AlertStatus status,
    LocalDateTime createdAt
) {}
