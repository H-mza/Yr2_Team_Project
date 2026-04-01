package com.teamproject8.backend.dto;

/**
 * Aggregated menu-line sales for a staff member (waiter) from completed orders they were assigned to.
 *
 * @param staffId Waiter staff user id (same as {@link com.teamproject8.backend.models.UserInfo} id).
 * @param totalSalesPence Sum of quantity × menu item price in pence for those orders.
 * @param completedOrderCount Distinct completed orders attributed to this waiter.
 */
public record StaffSalesSummaryDto(Long staffId, Long totalSalesPence, Long completedOrderCount) {}
