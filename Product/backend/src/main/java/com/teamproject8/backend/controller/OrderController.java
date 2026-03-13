package com.teamproject8.backend.controller;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.teamproject8.backend.dto.OrderDto;
import com.teamproject8.backend.dto.OrderReadyEvent;
import com.teamproject8.backend.mapper.OrderMapper;
import com.teamproject8.backend.models.MenuItem;
import com.teamproject8.backend.models.Order;
import com.teamproject8.backend.models.OrderMenuItem;
import com.teamproject8.backend.models.enums.OrderStatus;
import com.teamproject8.backend.repository.MenuItemRepository;
import com.teamproject8.backend.repository.OrderMenuItemRepository;
import com.teamproject8.backend.repository.OrderRepository;
import com.teamproject8.backend.service.NotificationService;

/**
 * API endpoint controller for Order.
 */
@RestController
@RequestMapping("/order")
public class OrderController {

  private OrderRepository orderRepository;
  private MenuItemRepository menuItemRepository;
  private OrderMenuItemRepository omiRepository;
  private OrderMapper orderMapper;
  private NotificationService notificationService;

  /**
   * Construct controller with injected dependencies.
   *
   * @param orderRepository OrderRepository dependency.
   * @param menuItemRepository MenuItemRepository dependency.
   * @param omiRepository OrderMenuItemRepository dependency.
   * @param orderMapper OrderMapper dependency.
   * @param notificationService NotificationService dependency.
   */
  public OrderController(
      OrderRepository orderRepository,
      MenuItemRepository menuItemRepository,
      OrderMenuItemRepository omiRepository,
      OrderMapper orderMapper,
      NotificationService notificationService
  ) {
    this.orderRepository = orderRepository;
    this.menuItemRepository = menuItemRepository;
    this.omiRepository = omiRepository;
    this.orderMapper = orderMapper;
    this.notificationService = notificationService;
  }

  /**
   * API endpoint to create an Order.
   *
   * @param order The order to be created.
   * @return Response status.
   */
  @PostMapping
  public ResponseEntity<OrderDto> create(@RequestBody Order order) {
    order.setStatus(OrderStatus.ORDERED);
    return ResponseEntity.ok(
        orderMapper.toDto(orderRepository.save(order)));
  }

  /**
   * An endpoint to get the orders from the database.
   *
   * @return Response status.
   */
  @GetMapping
  public ResponseEntity<List<OrderDto>> getAll() {
    return ResponseEntity.ok(orderRepository.findAll()
        .stream()
        .map(orderMapper::toDto)
        .toList()
    );
  }

  /**
   * API endpoint to update order status.
   *
   * @param id ID of Order to update status for
   * @param params The new status for the order.
   * @return Response status.
   */
  @PatchMapping("/{id}/status")
  public ResponseEntity<OrderDto> updateStatus(@PathVariable Long id,
      @RequestBody Map<String, String> params) {
    Order order = orderRepository.findById(id).orElseThrow();
    String statusString = params.get("status");
    try {
      OrderStatus status = OrderStatus.valueOf(statusString);
      order.setStatus(status);
      Order saved = orderRepository.save(order);
      if (status == OrderStatus.READY) {
        notificationService.notifyOrderReady(
            new OrderReadyEvent(saved.getId(), saved.getTableNumber()));
      }
      return ResponseEntity.ok(orderMapper.toDto(saved));
    } catch (IllegalArgumentException e) {
      return ResponseEntity.badRequest().build();
    }
  }

  /**
   * API endpoint for adding/removing items from an order.
   *
   * @param id The id of the order the item is in.
   * @param params The id and quantity of the item being added.
   * @return Response status.
   */
  @PostMapping("/{id}/item")
  public ResponseEntity<OrderDto> setItem(@PathVariable Long id,
      @RequestBody Map<String, Long> params) {
    Order order = orderRepository.findById(id).orElseThrow();
    MenuItem menuItem = menuItemRepository.findById(params.get("itemId")).orElseThrow();
    Long quantity = params.get("quantity");
    Optional<OrderMenuItem> existing =
        omiRepository.findByOrderIdAndMenuItemId(order.getId(), menuItem.getId());
    if (existing.isPresent()) {
      OrderMenuItem omi = existing.get();
      if (quantity == 0L) {
        order.getOrderMenuItems().remove(omi);
        menuItem.getOrderMenuItems().remove(omi);
        order.getOrderMenuItems().remove(omi);
        menuItem.getOrderMenuItems().remove(omi);
        omiRepository.delete(omi);
      } else {
        omi.setQuantity(quantity);
        omiRepository.save(omi);
      }
    } else {
      if (quantity > 0L) {
        OrderMenuItem omi = new OrderMenuItem(order, menuItem, quantity);
        order.getOrderMenuItems().add(omi);
        menuItem.getOrderMenuItems().add(omi);
        omiRepository.save(omi);
      }
    }
    return ResponseEntity.ok(
        orderMapper.toDto(orderRepository.save(order)));
  }

}
