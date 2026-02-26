package com.teamproject8.backend.mapper;

import static java.util.stream.Collectors.toList;

import com.teamproject8.backend.dto.MenuItemDto;
import com.teamproject8.backend.models.MenuItem;
import org.springframework.stereotype.Component;

/**
 * Mapper for MenuCategory, MenuCategoryDTO.
 */
@Component
public class MenuItemMapper {

  private final MenuCategoryMapper menuCategoryMapper;
  private final AllergenMapper allergenMapper;
  private final DietaryRestrictionMapper dietaryRestrictionMapper;

  /**
   * Construct MenuItemMapper with injected mapper dependencies.
   *
   * @param menuCategoryMapper       MenuCategoryMapper.
   * @param allergenMapper           AllergenMapper.
   * @param dietaryRestrictionMapper DietaryRestrictionMapper.
   */
  public MenuItemMapper(
      MenuCategoryMapper menuCategoryMapper,
      AllergenMapper allergenMapper,
      DietaryRestrictionMapper dietaryRestrictionMapper) {
    this.menuCategoryMapper = menuCategoryMapper;
    this.allergenMapper = allergenMapper;
    this.dietaryRestrictionMapper = dietaryRestrictionMapper;
  }

  /**
   * Map MenuItem to MenuItemDTO.
   *
   * @param menuItem MenuItem to map.
   * @return MenuItemDTO.
   */
  public MenuItemDto toDto(MenuItem menuItem) {

    return new MenuItemDto(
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