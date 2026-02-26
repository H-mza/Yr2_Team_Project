package com.teamproject8.backend.dto;

/**
 * DTO for allergen.
 *
 * @param id   ID of allergen.
 * @param name Name of allergen.
 */
public record AllergenDto(
    Long id,
    String name
) {
}