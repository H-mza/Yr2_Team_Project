package com.teamproject8.backend.mapper;

import com.teamproject8.backend.dto.OrderDto;
import com.teamproject8.backend.dto.OrderMenuItemDto;
import com.teamproject8.backend.models.Order;
import com.teamproject8.backend.models.OrderMenuItem;
import java.util.List;
import org.springframework.stereotype.Component;

/**
 * Mapper for Order, OrderDto.
 */
@Component
public class OrderMapper {

  private CustomerMapper customerMapper;
  private MenuItemMapper menuItemMapper;
  private StaffMapper staffMapper;

  /**
   * Construct with mapper dependencies.
   *
   * @param customerMapper CustomerMapper dependency.
   * @param menuItemMapper MenuItemMapper dependency.
   */
  public OrderMapper(
      CustomerMapper customerMapper,
      MenuItemMapper menuItemMapper, StaffMapper staffMapper
  ) {
    this.customerMapper = customerMapper;
    this.menuItemMapper = menuItemMapper;
    this.staffMapper = staffMapper;
  }

  /**
   * Helper function to map OrderMenuItem to OrderMenuItemDto.
   *
   * @param orderMenuItem OrderMenuItem to map.
   * @return OrderMenuItemDto.
   */
  private OrderMenuItemDto toDto(OrderMenuItem orderMenuItem) {
    return new OrderMenuItemDto(
        orderMenuItem.getId(),
        menuItemMapper.toDto(orderMenuItem.getMenuItem()),
        orderMenuItem.getQuantity()
    );
  }

  /**
   * Map Order to OrderDto.
   *
   * @param order Order to map.
   * @return OrderDto.
   */
  public OrderDto toDto(Order order) {
    List<OrderMenuItemDto> items = order.getOrderMenuItems()
        .stream()
        .map(this::toDto)
        .toList();
    return new OrderDto(
        order.getId(),
        order.getCreationTime(),
        order.getTableNumber(),
        order.getStatus(),
        order.getCustomer() != null ? customerMapper.toDto(order.getCustomer()) : null,
        order.getWaiter() != null ? staffMapper.toDto(order.getWaiter()) : null,
        items
    );
  }
}
