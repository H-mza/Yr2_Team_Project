package com.teamproject8.backend.dto;

/**
 * DTO for OrderMenuItem.
 *
 * @param id        Id of OrderMenuItem.
 * @param menuItem  MenuItemDto instance.
 * @param quanity   Quantity of item in order.
 * @param unitPrice Price of a single MenuItem when the order was placed.
 */
public record OrderMenuItemDto(
    Long id,
    MenuItemDto menuItem,
    Long quanity,
    Long unitPrice
) {
}
