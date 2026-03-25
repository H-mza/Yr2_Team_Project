package com.teamproject8.backend.dto.events;

import com.teamproject8.backend.dto.OrderDto;

/**
 * DTO representing a waiter assigned notification event.
 */
public record WaiterAssignedEvent(OrderDto orderDto) {}
