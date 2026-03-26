package com.teamproject8.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * DTO for allergen.
 *
 * @param id   ID of allergen.
 * @param name Name of allergen.
 */
public record AllergenDto(
    Long id,
      @NotBlank(message = "Name cannot be blank")
      @Size(min = 1, max = 255, message = "Name must be 1-255 characters long")
    String name
) {
}
