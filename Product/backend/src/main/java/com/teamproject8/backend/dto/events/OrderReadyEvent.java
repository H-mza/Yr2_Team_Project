package com.teamproject8.backend.dto.events;

import com.teamproject8.backend.dto.OrderDto;

/**
 * DTO representing an order-ready notification event.
 */
public record OrderReadyEvent(OrderDto orderDto) {}
