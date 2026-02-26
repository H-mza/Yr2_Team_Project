package com.teamproject8.backend.mapper;

import com.teamproject8.backend.dto.MenuCategoryDTO;
import com.teamproject8.backend.models.MenuCategory;
import org.springframework.stereotype.Component;

@Component
public class MenuCategoryMapper {

    public MenuCategoryDTO toDto(MenuCategory menuCategory) {
        return new MenuCategoryDTO(
                menuCategory.getId(),
                menuCategory.getName(),
                menuCategory.getDisplayOrder()
        );
    }
}