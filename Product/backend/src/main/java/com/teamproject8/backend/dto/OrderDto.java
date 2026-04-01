package com.teamproject8.backend.dto;

import com.teamproject8.backend.models.enums.OrderStatus;
import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO for Order.
 *
 * @param id ID of order
 * @param creationTime Time of creation.
 * @param completedTime Time of completion (nullable).
 * @param tableNumber Table number of order.
 * @param status Current status of order.
 * @param customer Customer order belongs to.
 * @param items List of items in order.
 * @param note Optional note for order.
 */
public record OrderDto(
    Long id,
    LocalDateTime creationTime,
    LocalDateTime completedTime,
    Long tableNumber,
    Boolean paidFor,
    OrderStatus status,
    CustomerDto customer,
    StaffDto waiter,
    List<OrderMenuItemDto> items,
    String note
) {
}
