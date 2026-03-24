package com.teamproject8.backend.dto.events;

import com.teamproject8.backend.dto.OrderDto;

/**
 * DTO representing an order-preparing notification event.
 */
public record OrderPreparingEvent(OrderDto orderDto) {}
