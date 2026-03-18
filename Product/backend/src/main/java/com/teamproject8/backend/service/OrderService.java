package com.teamproject8.backend.service;

import com.teamproject8.backend.dto.events.OrderCancelledEvent;
import com.teamproject8.backend.dto.events.OrderCompleteEvent;
import com.teamproject8.backend.dto.events.OrderCreatedEvent;
import com.teamproject8.backend.dto.events.OrderDeliveredEvent;
import com.teamproject8.backend.dto.events.OrderPreparingEvent;
import com.teamproject8.backend.dto.events.OrderReadyEvent;
import com.teamproject8.backend.mapper.OrderMapper;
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
  private final OrderMapper orderMapper;

  private final NotificationService notificationService;

  /**
   * Construct with injected dependencies.
   *
   * @param orderRepository OrderRepository dependency.
   * @param orderMapper OrderMapper dependency.
   * @param notificationService NotificationService dependency.
   */
  public OrderService(
      OrderRepository orderRepository,
      OrderMapper orderMapper,
      NotificationService notificationService
  ) {
    this.orderRepository = orderRepository;
    this.orderMapper = orderMapper;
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
   * Creates the appropriate event notification for the new OrderStatus.
   *
   * @param order The order being changed.
   * @param status The new OrderStatus.
   */
  private void notifyOrderStatusChanged(Order order, OrderStatus status) {
    switch (status) {
      case ORDERED:
        notificationService.notifyOrderCreated(
            new OrderCreatedEvent(orderMapper.toDto(order)));
        break;
      case PREPARING:
        notificationService.notifyOrderPreparing(
            new OrderPreparingEvent(orderMapper.toDto(order)));
        break;
      case READY:
        notificationService.notifyOrderReady(
            new OrderReadyEvent(orderMapper.toDto(order)));
        break;
      case DELIVERED:
        notificationService.notifyOrderDelivered(
            new OrderDeliveredEvent(orderMapper.toDto(order)));
        break;
      case CANCELLED:
        notificationService.notifyOrderCancelled(
            new OrderCancelledEvent(orderMapper.toDto(order)));
        break;
      case COMPLETE:
        notificationService.notifyOrderComplete(
            new OrderCompleteEvent(orderMapper.toDto(order)));
        break;
      default:
        throw new IllegalArgumentException(
            "OrderStatus " + status.name() + " doesn't have a notification handler.");
    }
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
    order = orderRepository.save(order);
    notifyOrderStatusChanged(order, status);
    return order;
  }
}
