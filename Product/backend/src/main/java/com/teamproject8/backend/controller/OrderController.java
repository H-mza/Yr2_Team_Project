package com.teamproject8.backend.controller;

import com.teamproject8.backend.models.Order;
import com.teamproject8.backend.repository.MenuItemRepository;
import com.teamproject8.backend.repository.OrderMenuItemRepository;
import com.teamproject8.backend.repository.OrderRepository;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;


/**
 * API endpoint controller for Order.
 */
@RestController
@RequestMapping("/order")
public class OrderController {

  private OrderRepository orderRepository;
  private MenuItemRepository menuItemRepository;
  private OrderMenuItemRepository omiRepository;

  /**
   * Construct controller with injected dependencies.
   *
   * @param orderRepository OrderRepository dependency.
   * @param menuItemRepository MenuItemRepository dependency.
   * @param omiRepository OrderMenuItemRepository dependency.
   */
  public OrderController(OrderRepository orderRepository, MenuItemRepository menuItemRepository,
      OrderMenuItemRepository omiRepository) {
    this.orderRepository = orderRepository;
    this.menuItemRepository = menuItemRepository;
    this.omiRepository = omiRepository;
  }

  /**
   * API endpoint to create an Order.
   *
   * @param order The order to be created.
   * @return Response status.
   */
  @GetMapping
  public ResponseEntity<Order> create(@RequestBody Order order) {
    return ResponseEntity.ok(orderRepository.save(order));
  }

  /**
   * An endpoint to get the orders from the database.
   *
   * @return Response status.
   */
  public ResponseEntity<List<Order>> getAll() {
    return ResponseEntity.ok((List<Order>) orderRepository.findAll());
  }
}
