package com.teamproject8.backend.dto;

/**
 * DTO for MenuCategory.
 *
 * @param id           ID of MenuCategory.
 * @param name         Name of MenuCategory.
 * @param displayOrder DisplayOrder of MenuCategory.
 */
public record MenuCategoryDto(
    Long id,
    String name,
    Long displayOrder
) {
}