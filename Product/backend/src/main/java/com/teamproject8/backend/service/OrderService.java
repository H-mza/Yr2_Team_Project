package com.teamproject8.backend.service;

import com.teamproject8.backend.dto.SseDto;
import com.teamproject8.backend.mapper.OrderMapper;
import com.teamproject8.backend.models.Customer;
import com.teamproject8.backend.models.MenuItem;
import com.teamproject8.backend.models.Order;
import com.teamproject8.backend.models.OrderMenuItem;
import com.teamproject8.backend.models.WaiterStaff;
import com.teamproject8.backend.models.enums.OrderStatus;
import com.teamproject8.backend.repository.OrderRepository;
import com.teamproject8.backend.repository.WaiterStaffRepository;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.springframework.data.rest.webmvc.ResourceNotFoundException;
import org.springframework.stereotype.Service;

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
  private final NotificationService notificationService;

  /**
   * Construct with injected dependencies.
   *
   * @param orderRepository OrderRepository dependency.
   * @param menuItemService MenuItemService dependency.
   * @param orderMenuItemService OrderMenuItemService dependency.
   * @param waiterStaffRepository WaiterStaffRepository dependency.
   * @param orderMapper OrderMapper dependency.
   * @param notificationService NotificationService dependency.
   */
  public OrderService(
      OrderRepository orderRepository,
      MenuItemService menuItemService,
      OrderMenuItemService orderMenuItemService,
      WaiterStaffRepository waiterStaffRepository,
      OrderMapper orderMapper,
      NotificationService notificationService
  ) {
    this.orderRepository = orderRepository;
    this.menuItemService = menuItemService;
    this.orderMenuItemService = orderMenuItemService;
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
    return !order.isPaidFor();
  }

  /**
   * Notifies all relevant listeners for an update on an order.
   *
   * @param order The order that has been updated.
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
    // Notify all admin.
    notificationService.getAdminChannel().notifyAll(event);
  }

  /**
   * Creates the appropriate event notification for the new OrderStatus.
   *
   * @param order The order being changed.
   * @param status The new OrderStatus.
   */
  private void notifyOrderStatusChanged(Order order, OrderStatus status) {
    String name = switch (status) {
      case ORDERED -> "order-created";
      case PREPARING -> "order-preparing";
      case READY -> "order-ready";
      case DELIVERED -> "order-delivered";
      case CANCELLED -> "order-cancelled";
      case COMPLETE -> "order-complete";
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
   * Notifies when an order's paid for state changes.
   *
   * @param order The order that was changed.
   */
  private void notifyOrderPaidFor(Order order) {
    notifyOrder(order, new SseDto("order-paid-for", orderMapper.toDto(order)));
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
    order = orderRepository.save(order);
    notifyWaiterAssigned(order);
    return order;
  }

  /**
   * Get orders by waiter by status.
   *
   * @param status Status to select.
   * @return List of rows.
   */
  public List<Object[]> summarizeSalesByWaiter(OrderStatus status) {
    return orderRepository
        .summarizeSalesByWaiterForStatus(status);
  }

  /**
   * Set the paid for state of an order.
   *
   * @param order The order to change.
   * @param paidFor The paid for state.
   * @return The updated order.
   */
  public Order setPaidFor(Order order, Boolean paidFor) {
    order.setPaidFor(paidFor);
    order = orderRepository.save(order);
    notifyOrderPaidFor(order);
    return order;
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
   * Add new Order with Customer.
   *
   * @param order Order to add.
   * @param customer Customer to add to Order.
   * @return Saved Order.
   */
  public Order add(Order order, Customer customer) {
    order.setCustomer(customer);
    return add(order);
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
    if (status == OrderStatus.COMPLETE) {
      order.setCompletedTime(LocalDateTime.now());
    }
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
   * @param order The Order instance.
   * @param menuItemId The MenuItem's ID.
   * @param quantity The new quantity (0 = remove item from order).
   * @return The updated Order.
   */
  public Order setItem(Order order, Long menuItemId, Long quantity) {
    MenuItem menuItem = menuItemService.get(menuItemId);
    OrderMenuItem orderMenuItem;
    try {
      orderMenuItem = orderMenuItemService.get(order.getId(), menuItemId);
    } catch (ResourceNotFoundException e) {
      orderMenuItem = new OrderMenuItem(order, menuItem, quantity);
      orderMenuItem.setUnitPrice(menuItem.getPrice());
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
    return order;
  }

  /**
   * Update the quantity for an item in the order and save it.
   *
   * @param orderId The Order's ID.
   * @param menuItemId The MenuItem's ID.
   * @param quantity The new quantity (0 = remove item from order).
   * @return The updated Order.
   */
  public Order setItem(Long orderId, Long menuItemId, Long quantity) {
    Order order = get(orderId);
    return orderRepository.save(
        setItem(order, menuItemId, quantity));
  }

  /**
   * Update the note on an Order.
   *
   * @param orderId The Order's ID.
   * @param note The note to set.
   * @return The updated Order.
   */
  public Order updateNote(Long orderId, String note) {
    Order order = get(orderId);
    order.setNote(note);
    return orderRepository.save(order);
  }
}
