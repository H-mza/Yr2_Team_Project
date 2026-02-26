package com.teamproject8.backend.mapper;

import com.teamproject8.backend.dto.AllergenDTO;
import com.teamproject8.backend.dto.DietaryRestrictionDTO;
import com.teamproject8.backend.models.Allergen;
import com.teamproject8.backend.models.DietaryRestriction;
import org.springframework.stereotype.Component;

@Component
public class DietaryRestrictionMapper {

    public DietaryRestrictionDTO toDto(DietaryRestriction dietaryRestriction) {
        return new DietaryRestrictionDTO(
                dietaryRestriction.getId(),
                dietaryRestriction.getName()
        );
    }
}