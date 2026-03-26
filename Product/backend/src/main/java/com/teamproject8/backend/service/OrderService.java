package com.teamproject8.backend.service;

import com.teamproject8.backend.dto.events.OrderCancelledEvent;
import com.teamproject8.backend.dto.events.OrderCompleteEvent;
import com.teamproject8.backend.dto.events.OrderCreatedEvent;
import com.teamproject8.backend.dto.events.OrderDeliveredEvent;
import com.teamproject8.backend.dto.events.OrderPreparingEvent;
import com.teamproject8.backend.dto.events.OrderReadyEvent;
import com.teamproject8.backend.mapper.OrderMapper;
import com.teamproject8.backend.models.Customer;
import com.teamproject8.backend.models.MenuItem;
import com.teamproject8.backend.models.Order;
import com.teamproject8.backend.models.OrderMenuItem;
import com.teamproject8.backend.models.WaiterStaff;
import com.teamproject8.backend.models.enums.OrderStatus;
import com.teamproject8.backend.repository.OrderMenuItemRepository;
import com.teamproject8.backend.repository.OrderRepository;
import com.teamproject8.backend.repository.UserInfoRepository;
import com.teamproject8.backend.repository.WaiterStaffRepository;
import org.springframework.data.rest.webmvc.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;

/**
 * Service for querying and performing operations on Order entities.
 */
@Service
public class OrderService {

  private final OrderRepository orderRepository;
  private final WaiterStaffRepository waiterStaffRepository;
  private final OrderMapper orderMapper;
  private final MenuItemService menuItemService;
  private final OrderMenuItemService orderMenuItemService;
  private final OrderMenuItemRepository omiRepository;
  private final UserInfoRepository userInfoRepository;
  private final NotificationService notificationService;

  /**
   * Construct with injected dependencies.
   *
   * @param orderRepository OrderRepository dependency.
   * @param menuItemService MenuItemService dependency.
   * @param orderMenuItemService OrderMenuItemService dependency.
   * @param omiRepository OrderMenuItemRepository dependency.
   * @param userInfoRepository UserInfoRepository dependency.
   * @param waiterStaffRepository WaiterStaffRepository dependency.
   * @param orderMapper OrderMapper dependency.
   * @param notificationService NotificationService dependency.
   */
  public OrderService(
      OrderRepository orderRepository,
      MenuItemService menuItemService,
      OrderMenuItemService orderMenuItemService,
      OrderMenuItemRepository omiRepository,
      UserInfoRepository userInfoRepository,
      WaiterStaffRepository waiterStaffRepository,
      OrderMapper orderMapper,
      NotificationService notificationService
  ) {
    this.orderRepository = orderRepository;
    this.menuItemService = menuItemService;
    this.orderMenuItemService = orderMenuItemService;
    this.omiRepository = omiRepository;
    this.userInfoRepository = userInfoRepository;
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
   * Assigns a waiter to an order.
   *
   * @param orderId The ID of the order.
   * @param waiterId The ID of the waiter to assign.
   * @return The updated order.
   * @throws IllegalArgumentException if order or waiter not found.
   */
  public Order assignWaiter(Long orderId, Long waiterId) {
    Order order = orderRepository.findById(orderId)
        .orElseThrow(() -> new ResourceNotFoundException("Order doesn't exist"));
    WaiterStaff waiter = waiterStaffRepository.findById(waiterId)
        .orElseThrow(() -> new ResourceNotFoundException("Waiter doesn't exist"));
    order.setWaiter(waiter);
    return orderRepository.save(order);
  }

  /**
   * Add new Order.
   *
   * @param order Order to add.
   * @return Saved Order.
   */
  public Order add(Order order) {
    if (order.getOrderMenuItems() == null) {
      order.setOrderMenuItems(new ArrayList<>());
    }
    return orderRepository.save(order);
  }

  /**
   * Get all Orders.
   *
   * @return List of orders.
   */
  public List<Order> getAll() {
    return orderRepository.findAll();
  }

  /**
   * Get Order by ID.
   *
   * @param id The Order's ID.
   * @return Order.
   */
  public Order get(Long id) {
    return orderRepository
        .findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Order doesn't exist"));
  }

  /**
   * Update an Order's OrderStatus.
   *
   * @param order The Order to update.
   * @param status The OrderStatus.
   * @return The updated order.
   */
  public Order updateOrderStatus(Order order, OrderStatus status) {
    order.setStatus(status);
    order = orderRepository.save(order);
    notifyOrderStatusChanged(order, status);
    return order;
  }

  /**
   * Update an Order's OrderStatus.
   * Overload for update from ID, String.
   *
   * @param id The Order's ID.
   * @param statusName The OrderStatus name.
   * @return The updated Order.
   */
  public Order updateOrderStatus(Long id, String statusName) {
    Order order = get(id);
    try {
      OrderStatus status = OrderStatus.valueOf(statusName);
      return updateOrderStatus(order, status);
    } catch (IllegalArgumentException e) {
      throw new ResourceNotFoundException("OrderStatus doesn't exist");
    }
  }

  /**
   * Update the quantity for an item in the order.
   *
   * @param orderId The Order's ID.
   * @param menuItemId The MenuItem's ID.
   * @param quantity The new quantity (0 = remove item from order).
   * @return The updated Order.
   */
  public Order setItem(Long orderId, Long menuItemId, Long quantity) {
    Order order = get(orderId);
    MenuItem menuItem = menuItemService.get(menuItemId);

    OrderMenuItem orderMenuItem;
    try {
      orderMenuItem = orderMenuItemService.get(orderId, menuItemId);
    } catch (ResourceNotFoundException e) {
      orderMenuItem = new OrderMenuItem(order, menuItem, quantity);
      order.getOrderMenuItems().add(orderMenuItem);
      menuItem.getOrderMenuItems().add(orderMenuItem);
      orderMenuItem = orderMenuItemService.add(orderMenuItem);
    }
    if (quantity.equals(0L)) {
      order.getOrderMenuItems().remove(orderMenuItem);
      menuItem.getOrderMenuItems().remove(orderMenuItem);
      orderMenuItemService.delete(orderMenuItem);
    } else {
      orderMenuItem.setQuantity(quantity);
      orderMenuItemService.update(
          orderMenuItem.getId(), orderMenuItem);
    }
    return orderRepository.save(order);
  }
}
