package com.teamproject8.backend.mapper;

import com.teamproject8.backend.dto.OrderMenuItemDto;
import com.teamproject8.backend.models.OrderMenuItem;
import org.springframework.stereotype.Component;

/**
 * Mapper for OrderMenuItem, OrderMenuItemDto.
 */
@Component
public class OrderMenuItemMapper {

  private MenuItemMapper menuItemMapper;

  /**
   * construct with mapper dependencies.
   *
   * @param menuItemMapper MenuItemMapper dependency.
   */
  public OrderMenuItemMapper(MenuItemMapper menuItemMapper) {
    this.menuItemMapper = menuItemMapper;
  }

  /**
   * Map OrderMenuItem to OrderMenuItemDto.
   *
   * @param orderMenuItem OrderMenuItem to map.
   * @return OrderMenuItemDto.
   */
  public OrderMenuItemDto toDto(OrderMenuItem orderMenuItem) {
    return new OrderMenuItemDto(
        orderMenuItem.getId(),
        menuItemMapper.toDto(
            orderMenuItem.getMenuItem()),
            orderMenuItem.getQuantity(),
            orderMenuItem.getCustomisation(),
            orderMenuItem.getUnitPrice()
        );
  }
}
