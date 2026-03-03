package com.teamproject8.backend.mapper;

import com.teamproject8.backend.dto.CustomerDto;
import com.teamproject8.backend.dto.OrderDto;
import com.teamproject8.backend.dto.OrderMenuItemDto;
import com.teamproject8.backend.models.Customer;
import com.teamproject8.backend.models.Order;
import com.teamproject8.backend.models.OrderMenuItem;
import org.springframework.stereotype.Component;
import java.util.List;

/**
 * Mapper for Order, OrderDto.
 */
@Component
public class OrderMapper {

  private CustomerMapper customerMapper;
  private MenuItemMapper menuItemMapper;

  /**
   * Construct with mapper dependencies.
   *
   * @param customerMapper CustomerMapper dependency.
   * @param menuItemMapper MenuItemMapper dependency.
   */
  public OrderMapper(
      CustomerMapper customerMapper,
      MenuItemMapper menuItemMapper
  ) {
    this.customerMapper = customerMapper;
    this.menuItemMapper = menuItemMapper;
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
        customerMapper.toDto(order.getCustomer()),
        items
    );
  }

  /**
   * Map OrderDto to Order.
   *
   * @param customerDto OrderDto to map.
   * @return Order.
   */
  public Customer toOrder(CustomerDto customerDto) {
    Customer customer = new Customer();
    customer.setId(customerDto.getId());
    customer.setName(customerDto.getName());
    customer.setEmail(customerDto.getEmail());
    customer.setPassword(null);
    customer.setRoles(String.join(",", customerDto.getRoles()));
    return customer;
  }
}
