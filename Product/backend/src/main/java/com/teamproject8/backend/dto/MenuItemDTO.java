package com.teamproject8.backend.dto;

import java.util.List;

public record MenuItemDTO (
    Long id,
    String name,
    String description,
    Double price,
    Long calories,
    Long stock,
    MenuCategoryDTO menuCategory,
    List<AllergenDTO> allergens,
    List<DietaryRestrictionDTO> dietaryRestrictions
) {}