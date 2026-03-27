package com.teamproject8.backend.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import java.util.List;

/**
 * DTO for MenuItem.
 *
 * @param id ID of MenuItem.
 * @param name Name of MenuItem.
 * @param description Description of MenuItem.
 * @param price Price of MenuItem.
 * @param costToCreate Cost to create MenuItem.
 * @param calories Calories of MenuItem.
 * @param stock Stock of MenuItem.
 * @param menuCategory Category of MenuItem.
 * @param allergens List of allergens.
 * @param dietaryRestrictions List of dietary restrictions.
 */
public record MenuItemDto(
    Long id,
    @NotBlank(message = "name must not be empty") String name,
    String description,
    @Min(value = 0, message = "price must be non-negative") Long price,
    @Min(value = 0, message = "costToCreate must be non-negative") Long costToCreate,
    @Min(value = 0, message = "calories must be non-negative") Long calories,
    @Min(value = 0, message = "stock must be non-negative") Long stock,
    String imageUrl,
    MenuCategoryDto menuCategory,
    List<AllergenDto> allergens,
    List<DietaryRestrictionDto> dietaryRestrictions
) {
}
