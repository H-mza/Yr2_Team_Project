package com.teamproject8.backend.mapper;

import static java.util.stream.Collectors.toList;

import com.teamproject8.backend.dto.MenuItemDTO;
import com.teamproject8.backend.models.MenuItem;
import org.springframework.stereotype.Component;

@Component
public class MenuItemMapper {

    private final MenuCategoryMapper menuCategoryMapper;
    private final AllergenMapper allergenMapper;
    private final DietaryRestrictionMapper dietaryRestrictionMapper;

    public MenuItemMapper(
            MenuCategoryMapper menuCategoryMapper,
            AllergenMapper allergenMapper,
            DietaryRestrictionMapper dietaryRestrictionMapper) {
        this.menuCategoryMapper = menuCategoryMapper;
        this.allergenMapper = allergenMapper;
        this.dietaryRestrictionMapper = dietaryRestrictionMapper;
    }

    public MenuItemDTO toDto(MenuItem menuItem) {

        return new MenuItemDTO(
                menuItem.getId(),
                menuItem.getName(),
                menuItem.getDescription(),
                menuItem.getPrice(),
                menuItem.getCalories(),
                menuItem.getStock(),
                menuCategoryMapper.toDto(menuItem.getMenuCategory()),
                menuItem.getAllergens()
                        .stream()
                        .map(allergenMapper::toDto)
                        .collect(toList()),
                menuItem.getDietaryRestrictions()
                        .stream()
                        .map(dietaryRestrictionMapper::toDto)
                        .collect(toList())
        );
    }
}