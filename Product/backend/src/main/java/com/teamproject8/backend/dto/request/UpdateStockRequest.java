package com.teamproject8.backend.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/**
 * DTO for an update stock request.
 * Validates stock field.
 *
 * @param stock The new stock value.
 */
public record UpdateStockRequest(
    @NotNull(message = "stock is required")
    @Min(value = 0, message = "stock must be non-negative")
    Long stock
) {}
