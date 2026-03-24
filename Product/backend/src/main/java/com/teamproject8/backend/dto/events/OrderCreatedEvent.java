package com.teamproject8.backend.dto.events;

import com.teamproject8.backend.dto.OrderDto;

/**
 * DTO representing an order-created event.
 */
public record OrderCreatedEvent(OrderDto orderDto) {}
