package com.teamproject8.backend.dto;

/**
 * DTO representing an order-ready notification event sent to waiter clients.
 */
public record OrderReadyEvent(Long orderId, Long tableNumber) {}
