package com.teamproject8.backend.service;

import com.teamproject8.backend.dto.events.OrderCancelledEvent;
import com.teamproject8.backend.dto.events.OrderCompleteEvent;
import com.teamproject8.backend.dto.events.OrderCreatedEvent;
import com.teamproject8.backend.dto.events.OrderDeliveredEvent;
import com.teamproject8.backend.dto.events.OrderPreparingEvent;
import com.teamproject8.backend.dto.events.OrderReadyEvent;
import com.teamproject8.backend.dto.events.WaiterAssignedEvent;
import com.teamproject8.backend.mapper.OrderMapper;
import com.teamproject8.backend.models.Customer;
import com.teamproject8.backend.models.Order;
import com.teamproject8.backend.models.WaiterStaff;
import com.teamproject8.backend.models.enums.OrderStatus;
import com.teamproject8.backend.repository.OrderRepository;
import com.teamproject8.backend.repository.WaiterStaffRepository;
import org.springframework.stereotype.Service;

/**
 * Service for order-related operations.
 */
@Service
public class OrderService {

  private final OrderRepository orderRepository;
  private final WaiterStaffRepository waiterStaffRepository;
  private final OrderMapper orderMapper;

  private final NotificationService notificationService;

  /**
   * Construct with injected dependencies.
   *
   * @param orderRepository OrderRepository dependency.
   * @param waiterStaffRepository WaiterStaffRepository dependency.
   * @param orderMapper OrderMapper dependency.
   * @param notificationService NotificationService dependency.
   */
  public OrderService(
      OrderRepository orderRepository,
      WaiterStaffRepository waiterStaffRepository,
      OrderMapper orderMapper,
      NotificationService notificationService
  ) {
    this.orderRepository = orderRepository;
    this.waiterStaffRepository = waiterStaffRepository;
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
   * Notifies all relevant listeners for an update on an order.
   *
   * @param order The order that has been updated.
   * @param name The name of the event.
   * @param event The event object containing relevant data.
   */
  private void notifyOrder(Order order, String name, Object event) {

    // Notify customer.
    Customer customer = order.getCustomer();
    if (customer != null) {
      notificationService.getCustomerChannel().notify(customer, name, event);
    }

    // Notify assigned waiter if exists, else notify all waiters.
    WaiterStaff waiter = order.getWaiter();
    if (waiter != null) {
      notificationService.getWaiterChannel().notify(waiter, name, event);
    } else {
      notificationService.getWaiterChannel().notifyAll(name, event);
    }

    // Notify all kitchen.
    notificationService.getKitchenChannel().notifyAll(name, event);
  }

  /**
   * Creates the appropriate event notification for the new OrderStatus.
   *
   * @param order The order being changed.
   * @param status The new OrderStatus.
   */
  private void notifyOrderStatusChanged(Order order, OrderStatus status) {
    String name;
    Object event = switch (status) {
      case ORDERED -> {
        name = "order-created";
        yield new OrderCreatedEvent(orderMapper.toDto(order));
      }
      case PREPARING -> {
        name = "order-preparing";
        yield new OrderPreparingEvent(orderMapper.toDto(order));
      }
      case READY -> {
        name = "order-ready";
        yield new OrderReadyEvent(orderMapper.toDto(order));
      }
      case DELIVERED -> {
        name = "order-delivered";
        yield new OrderDeliveredEvent(orderMapper.toDto(order));
      }
      case CANCELLED -> {
        name = "order-cancelled";
        yield new OrderCancelledEvent(orderMapper.toDto(order));
      }
      case COMPLETE -> {
        name = "order-complete";
        yield new OrderCompleteEvent(orderMapper.toDto(order));
      }
      default -> throw new IllegalArgumentException(
          "OrderStatus " + status.name() + " doesn't have a notification handler.");
    };

    notifyOrder(order, name, event);
  }

  /**
   * Notifies when an order has a waiter assigned to it.
   *
   * @param order The order being assigned to.
   */
  private void notifyWaiterAssigned(Order order) {

    notifyOrder(order, "waiter-assigned", new WaiterAssignedEvent(orderMapper.toDto(order)));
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

  /**
   * Assigns a waiter to an order.
   *
   * @param orderId The ID of the order.
   * @param waiterId The ID of the waiter to assign.
   * @return The updated order.
   * @throws IllegalArgumentException if order or waiter not found.
   */
  public Order assignWaiter(Long orderId, Long waiterId) {
    Order order = orderRepository.findById(orderId)
        .orElseThrow(() -> new IllegalArgumentException("Order not found: " + orderId));
    WaiterStaff waiter = waiterStaffRepository.findById(waiterId)
        .orElseThrow(() -> new IllegalArgumentException("Waiter not found: " + waiterId));
    order.setWaiter(waiter);
    order = orderRepository.save(order);
    notifyWaiterAssigned(order);
    return order;
  }
}
