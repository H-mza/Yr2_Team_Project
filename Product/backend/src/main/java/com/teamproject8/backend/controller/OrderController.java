package com.teamproject8.backend.controller;

import com.teamproject8.backend.dto.OrderDto;
import com.teamproject8.backend.mapper.OrderMapper;
import com.teamproject8.backend.models.Customer;
import com.teamproject8.backend.models.MenuItem;
import com.teamproject8.backend.models.Order;
import com.teamproject8.backend.models.OrderMenuItem;
import com.teamproject8.backend.models.UserInfo;
import com.teamproject8.backend.models.enums.OrderStatus;
import com.teamproject8.backend.repository.MenuItemRepository;
import com.teamproject8.backend.repository.OrderMenuItemRepository;
import com.teamproject8.backend.repository.OrderRepository;
import com.teamproject8.backend.repository.UserInfoRepository;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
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
  private UserInfoRepository userInfoRepository;
  private OrderMapper orderMapper;

  /**
   * Construct controller with injected dependencies.
   *
   * @param orderRepository OrderRepository dependency.
   * @param menuItemRepository MenuItemRepository dependency.
   * @param omiRepository OrderMenuItemRepository dependency.
   * @param orderMapper OrderMapper dependency.
   */
  public OrderController(
      OrderRepository orderRepository,
      MenuItemRepository menuItemRepository,
      OrderMenuItemRepository omiRepository,
      OrderMapper orderMapper, UserInfoRepository userInfoRepository
  ) {
    this.orderRepository = orderRepository;
    this.menuItemRepository = menuItemRepository;
    this.omiRepository = omiRepository;
    this.orderMapper = orderMapper;
    this.userInfoRepository = userInfoRepository;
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
    return ResponseEntity.ok(orderMapper.toDto(orderRepository.save(order)));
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
      return ResponseEntity.ok(orderMapper.toDto(orderRepository.save(order)));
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

  /**
   * API endpoint to create a new order for a specific customer.
   *
   * @param customerId ID of the customer
   * @param body Request body containing items and optional table number
   * @param authentication Authentication object of the current user
   * @return Response status containing the created order
   */
  @PostMapping("/{customerId}")
  public ResponseEntity<OrderDto> createForCustomer(@PathVariable Long customerId,
      @RequestBody Map<String, Object> body, Authentication authentication) {
    UserDetails userDetails = (UserDetails) authentication.getPrincipal();
    String email = userDetails.getUsername();

    UserInfo userInfo = userInfoRepository.findById(customerId).orElseThrow();
    if (!(userInfo instanceof Customer customer)) {
      return ResponseEntity.badRequest().build();
    }

    // Restrict access
    boolean isStaff = authentication.getAuthorities().stream().anyMatch(
        a -> List.of("ROLE_WAITER", "ROLE_KITCHEN", "ROLE_ADMIN").contains(a.getAuthority()));

    if (!isStaff && !customer.getEmail().equals(email)) {
      return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
    }

    Order order = new Order();
    order.setCustomer(customer);
    order.setStatus(OrderStatus.ORDERED);

    if (body.containsKey("tableNumber")) {
      order.setTableNumber(Long.valueOf(body.get("tableNumber").toString()));
    }

    List<Map<String, Object>> items = (List<Map<String, Object>>) body.get("items");
    for (Map<String, Object> itemMap : items) {
      Long itemId = Long.valueOf(itemMap.get("itemId").toString());
      Long quantity = Long.valueOf(itemMap.get("quantity").toString());

      MenuItem menuItem = menuItemRepository.findById(itemId).orElseThrow();
      OrderMenuItem omi = new OrderMenuItem(order, menuItem, quantity);

      order.getOrderMenuItems().add(omi);
      menuItem.getOrderMenuItems().add(omi);

      omiRepository.save(omi);
    }

    return ResponseEntity.ok(orderMapper.toDto(orderRepository.save(order)));
  }
}
