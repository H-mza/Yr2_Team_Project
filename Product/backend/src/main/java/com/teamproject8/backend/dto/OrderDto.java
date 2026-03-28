package com.teamproject8.backend.dto;

import com.teamproject8.backend.models.enums.OrderStatus;
import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO for Order.
 *
 * @param id ID of order
 * @param creationTime Creation time of order.
 * @param tableNumber Table number of order.
 * @param status Current status of order.
 * @param customer Customer order belongs to.
 * @param items List of items in order.
 */
public record OrderDto(
    Long id,
    LocalDateTime creationTime,
    Long tableNumber,
    Boolean paidFor,
    OrderStatus status,
    CustomerDto customer,
    StaffDto waiter,
    List<OrderMenuItemDto> items
) {
}
