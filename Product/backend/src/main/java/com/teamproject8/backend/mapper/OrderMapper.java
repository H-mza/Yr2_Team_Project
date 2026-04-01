package com.teamproject8.backend.mapper;

import com.teamproject8.backend.dto.OrderDto;
import com.teamproject8.backend.dto.OrderMenuItemDto;
import com.teamproject8.backend.models.Order;
import java.util.List;
import org.springframework.stereotype.Component;

/**
 * Mapper for Order, OrderDto.
 */
@Component
public class OrderMapper {

  private CustomerMapper customerMapper;
  private OrderMenuItemMapper omiMapper;
  private StaffMapper staffMapper;

  /**
   * Construct with mapper dependencies.
   *
   * @param customerMapper CustomerMapper dependency.
   * @param staffMapper StaffMapper dependency.
   * @param omiMapper OrderMenuItemMapper dependency.
   */
  public OrderMapper(
      CustomerMapper customerMapper,
      OrderMenuItemMapper omiMapper, StaffMapper staffMapper
  ) {
    this.customerMapper = customerMapper;
    this.omiMapper = omiMapper;
    this.staffMapper = staffMapper;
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
        .map(omiMapper::toDto)
        .toList();
    return new OrderDto(
        order.getId(),
        order.getCreationTime(),
        order.getCompletedTime(),
        order.getTableNumber(),
        order.isPaidFor(),
        order.getStatus(),
        order.getCustomer() != null ? customerMapper.toDto(order.getCustomer()) : null,
        order.getWaiter() != null ? staffMapper.toDto(order.getWaiter()) : null,
        items,
        order.getNote()
    );
  }
}
