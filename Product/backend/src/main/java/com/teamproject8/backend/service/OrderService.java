package com.teamproject8.backend.service;

import com.teamproject8.backend.dto.SseDto;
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
  private void notifyOrder(Order order, SseDto event) {

    // Notify customer.
    Customer customer = order.getCustomer();
    if (customer != null) {
      notificationService.getCustomerChannel().notify(customer, event);
    }

    // Notify assigned waiter if exists, else notify all waiters.
    WaiterStaff waiter = order.getWaiter();
    if (waiter != null) {
      notificationService.getWaiterChannel().notify(waiter, event);
    } else {
      notificationService.getWaiterChannel().notifyAll(event);
    }

    // Notify all kitchen.
    notificationService.getKitchenChannel().notifyAll(event);
  }

  /**
   * Creates the appropriate event notification for the new OrderStatus.
   *
   * @param order The order being changed.
   * @param status The new OrderStatus.
   */
  private void notifyOrderStatusChanged(Order order, OrderStatus status) {
    String name = switch (status) {
      case ORDERED -> {
        yield "order-created";
      }
      case PREPARING -> {
        yield "order-preparing";
      }
      case READY -> {
        yield "order-ready";
      }
      case DELIVERED -> {
        yield "order-delivered";
      }
      case CANCELLED -> {
        yield "order-cancelled";
      }
      case COMPLETE -> {
        yield "order-complete";
      }
      default -> throw new IllegalArgumentException(
          "OrderStatus " + status.name() + " doesn't have a notification handler.");
    };

    notifyOrder(order, new SseDto(name, orderMapper.toDto(order)));
  }

  /**
   * Notifies when an order has a waiter assigned to it.
   *
   * @param order The order being assigned to.
   */
  private void notifyWaiterAssigned(Order order) {

    notifyOrder(order, new SseDto("waiter-assigned", orderMapper.toDto(order)));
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
