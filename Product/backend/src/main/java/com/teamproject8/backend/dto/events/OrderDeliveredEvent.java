package com.teamproject8.backend.dto.events;

import com.teamproject8.backend.dto.OrderDto;

/**
 * DTO representing an order-delivered notification event.
 */
public record OrderDeliveredEvent(OrderDto orderDto) {}
