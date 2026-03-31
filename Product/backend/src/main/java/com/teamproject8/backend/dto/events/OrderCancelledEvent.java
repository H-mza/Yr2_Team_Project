package com.teamproject8.backend.dto.events;

import com.teamproject8.backend.dto.OrderDto;

/**
 * DTO representing an order-cancelled notification event.
 */
public record OrderCancelledEvent(OrderDto orderDto) {}
