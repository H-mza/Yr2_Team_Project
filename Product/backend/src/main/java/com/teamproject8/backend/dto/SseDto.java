package com.teamproject8.backend.dto;

/**
 * DTO containing the event name and data sent in a Server Sent Event.
 */
public record SseDto(
    String eventName,
    OrderDto orderDto
) {}

