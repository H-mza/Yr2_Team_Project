package com.teamproject8.backend.mapper;

import com.teamproject8.backend.dto.AllergenDto;
import com.teamproject8.backend.dto.DietaryRestrictionDto;
import com.teamproject8.backend.dto.MenuCategoryDto;
import com.teamproject8.backend.dto.MenuItemDto;
import com.teamproject8.backend.models.MenuItem;
import java.util.List;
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

    MenuCategoryDto menuCategoryDto = null;
    if (menuItem.getMenuCategory() != null) {
      menuCategoryDto = menuCategoryMapper.toDto(menuItem.getMenuCategory());
    }
    List<AllergenDto> allergenDtos = null;
    if (menuItem.getAllergens() != null) {
      allergenDtos = menuItem.getAllergens()
          .stream()
          .map(allergenMapper::toDto)
          .toList();
    }
    List<DietaryRestrictionDto> dietaryRestrictionDtos = null;
    if (menuItem.getAllergens() != null) {
      dietaryRestrictionDtos = menuItem.getDietaryRestrictions()
          .stream()
          .map(dietaryRestrictionMapper::toDto)
          .toList();
    }

    return new MenuItemDto(
        menuItem.getId(),
        menuItem.getName(),
        menuItem.getDescription(),
        menuItem.getPrice(),
        menuItem.getCostToCreate(),
        menuItem.getCalories(),
        menuItem.getStock(),
        menuItem.getImageUrl(),
        menuCategoryDto, allergenDtos, dietaryRestrictionDtos
    );
  }

  /**
   * Map MenuItemDTO to MenuItem.
   *
   * @param menuItemDto MenuItemDTO to map.
   * @return MenuItem.
   */
  public MenuItem toMenuItem(MenuItemDto menuItemDto) {

    MenuItem menuItem = new MenuItem();

    menuItem.setId(menuItemDto.id());
    menuItem.setName(menuItemDto.name());
    menuItem.setDescription(menuItemDto.description());
    menuItem.setPrice(menuItemDto.price());
    menuItem.setCostToCreate(menuItemDto.costToCreate());
    menuItem.setCalories(menuItemDto.calories());
    menuItem.setStock(menuItemDto.stock());
    if (menuItemDto.menuCategory() != null) {
      menuItem.setMenuCategory(
          menuCategoryMapper.toMenuCategory(menuItemDto.menuCategory()));
    }
    if (menuItemDto.allergens() != null) {
      menuItem.setAllergens(
          menuItemDto.allergens()
              .stream()
              .map(allergenMapper::toAllergen)
              .toList()
      );
    }
    if (menuItemDto.dietaryRestrictions() != null) {
      menuItem.setDietaryRestrictions(
          menuItemDto.dietaryRestrictions()
              .stream()
              .map(dietaryRestrictionMapper::toDietaryRestriction)
              .toList()
      );
    }

    return menuItem;
  }
}