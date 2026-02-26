package com.teamproject8.backend.mapper;

import com.teamproject8.backend.dto.MenuCategoryDto;
import com.teamproject8.backend.models.MenuCategory;
import org.springframework.stereotype.Component;

/**
 * Mapper for MenuCategory, MenuCategoryDTO.
 */
@Component
public class MenuCategoryMapper {

  /**
   * Map MenuCategory to MenuCategoryDTO.
   *
   * @param menuCategory MenuCategory to map.
   * @return MenuCategoryDTO.
   */
  public MenuCategoryDto toDto(MenuCategory menuCategory) {

    return new MenuCategoryDto(
        menuCategory.getId(),
        menuCategory.getName(),
        menuCategory.getDisplayOrder()
    );
  }

  /**
   * Map MenuCategoryDTO to MenuCategory.
   *
   * @param menuCategoryDto MenuCategoryDTO to map.
   * @return MenuCategory.
   */
  public MenuCategory toMenuCategory(MenuCategoryDto menuCategoryDto) {

    MenuCategory menuCategory = new MenuCategory();

    menuCategory.setId(menuCategoryDto.id());
    menuCategory.setName(menuCategoryDto.name());
    menuCategory.setDisplayOrder(menuCategoryDto.displayOrder());

    return menuCategory;
  }
}