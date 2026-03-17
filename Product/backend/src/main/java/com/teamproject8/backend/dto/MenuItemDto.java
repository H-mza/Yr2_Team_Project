package com.teamproject8.backend.dto;

import java.util.List;

/**
 * DTO for MenuItem.
 *
 * @param id                  ID of MenuItem.
 * @param name                Name of MenuItem.
 * @param description         Description of MenuItem.
 * @param price               Price of MenuItem.
 * @param calories            Calories of MenuItem.
 * @param stock               Stock of MenuItem.
 * @param menuCategory        Category of MenuItem.
 * @param allergens           List of allergens.
 * @param dietaryRestrictions List of dietary restrictions.
 */
public record MenuItemDto(
    Long id,
    String name,
    String description,
    Double price,
    Long calories,
    Long stock,
    String imageUrl,
    MenuCategoryDto menuCategory,
    List<AllergenDto> allergens,
    List<DietaryRestrictionDto> dietaryRestrictions
) {
}