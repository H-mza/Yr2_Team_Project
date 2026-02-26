package com.teamproject8.backend.mapper;

import com.teamproject8.backend.dto.AllergenDto;
import com.teamproject8.backend.models.Allergen;
import org.springframework.stereotype.Component;

/**
 * Mapper for Allergen, AllergenDTO.
 */
@Component
public class AllergenMapper {

  /**
   * Map Allergen to AllergenDTO.
   *
   * @param allergen Allergen to map.
   * @return AllergenDTo.
   */
  public AllergenDto toDto(Allergen allergen) {
    return new AllergenDto(
        allergen.getId(),
        allergen.getName()
    );
  }
}