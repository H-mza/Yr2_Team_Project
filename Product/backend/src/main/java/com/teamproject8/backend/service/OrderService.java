package com.teamproject8.backend.service;

import com.teamproject8.backend.dto.OrderCreatedEvent;
import com.teamproject8.backend.models.Order;
import com.teamproject8.backend.models.enums.OrderStatus;
import com.teamproject8.backend.repository.OrderRepository;
import org.springframework.stereotype.Service;

/**
 * Service for order-related operations.
 */
@Service
public class OrderService {

  private final OrderRepository orderRepository;

  private final NotificationService notificationService;

  /**
   * Construct with injected dependencies.
   *
   * @param orderRepository OrderRepository dependency.
   */
  public OrderService(OrderRepository orderRepository, NotificationService notificationService) {
    this.orderRepository = orderRepository;
    this.notificationService = notificationService;
  }

  /**
   * Determines if order can be paid for.
   *
   * @param order Order instance.
   * @return true if order can be paid for.
   */
  public boolean canOrderBePaid(Order order) {
    if (order.getStatus().equals(OrderStatus.CANCELLED)) {
      return false;
    }
    if (order.getStatus().equals(OrderStatus.COMPLETE)) {
      return false;
    }
    return true;
  }

  /**
   * Change status of order entity and save it.
   *
   * @param order Order instance.
   * @param status Status to set it to.
   * @return Updated order.
   */
  public Order updateOrderStatus(Order order, OrderStatus status) {
    order.setStatus(status);
    Order savedOrder = orderRepository.save(order);

    if (status == OrderStatus.ORDERED) {
      notificationService.notifyOrderCreated(
          new OrderCreatedEvent(savedOrder.getId(), savedOrder.getTableNumber()));
    }
    return savedOrder;
  }
}
