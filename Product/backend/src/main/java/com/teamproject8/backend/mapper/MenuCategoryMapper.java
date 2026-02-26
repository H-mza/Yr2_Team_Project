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
}