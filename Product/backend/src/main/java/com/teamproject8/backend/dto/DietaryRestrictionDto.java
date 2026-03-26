package com.teamproject8.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * DTO for DietaryRestriction.
 *
 * @param id   ID of DietaryRestriction.
 * @param name Name of DietaryRestriction.
 */
public record DietaryRestrictionDto(
    Long id,
      @NotBlank(message = "Name cannot be blank")
      @Size(min = 1, max = 255, message = "Name must be 1-255 characters long")
    String name
) {
}
