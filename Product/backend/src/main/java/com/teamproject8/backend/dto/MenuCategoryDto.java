package com.teamproject8.backend.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * DTO for MenuCategory.
 *
 * @param id           ID of MenuCategory.
 * @param name         Name of MenuCategory.
 * @param displayOrder DisplayOrder of MenuCategory.
 */
public record MenuCategoryDto(
    Long id,
      @NotBlank(message = "Name cannot be blank")
      @Size(min = 1, max = 255, message = "Name must be 1-255 characters long")
    String name,
      @Min(value = 0, message = "Display order must be non-negative")
    Long displayOrder
) {
}
