package com.teamproject8.backend.mapper;

import com.teamproject8.backend.dto.AllergenDTO;
import com.teamproject8.backend.models.Allergen;
import org.springframework.stereotype.Component;

@Component
public class AllergenMapper {

    public AllergenDTO toDto(Allergen allergen) {
        return new AllergenDTO(
                allergen.getId(),
                allergen.getName()
        );
    }
}