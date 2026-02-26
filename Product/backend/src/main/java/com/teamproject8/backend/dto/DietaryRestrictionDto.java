package com.teamproject8.backend.dto;

/**
 * DTO for DietaryRestriction.
 *
 * @param id   ID of DietaryRestriction.
 * @param name Name of DietaryRestriction.
 */
public record DietaryRestrictionDto(
    Long id,
    String name
) {
}