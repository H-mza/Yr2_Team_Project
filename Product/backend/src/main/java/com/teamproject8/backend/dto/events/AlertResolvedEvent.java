package com.teamproject8.backend.dto.events;

/**
 * Payload for SSE when an alert is resolved.
 */
public record AlertResolvedEvent(Long id, Integer tableNumber) {}
