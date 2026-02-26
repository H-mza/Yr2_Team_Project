package com.teamproject8.backend.mapper;

import com.teamproject8.backend.dto.DietaryRestrictionDto;
import com.teamproject8.backend.models.DietaryRestriction;
import org.springframework.stereotype.Component;

/**
 * Mapper for DietaryRestriction, DietaryRestrictionDTO.
 */
@Component
public class DietaryRestrictionMapper {

  /**
   * Map DietaryRestriction to DietaryRestrictionDTO.
   *
   * @param dietaryRestriction DietaryRestriction to map.
   * @return DietaryRestrictionDTO.
   */
  public DietaryRestrictionDto toDto(DietaryRestriction dietaryRestriction) {
    return new DietaryRestrictionDto(
        dietaryRestriction.getId(),
        dietaryRestriction.getName()
    );
  }
}