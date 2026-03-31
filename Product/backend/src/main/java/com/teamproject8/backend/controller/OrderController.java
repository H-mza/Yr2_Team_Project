package com.teamproject8.backend.controller;

import com.teamproject8.backend.dto.OrderDto;
import com.teamproject8.backend.mapper.OrderMapper;
import com.teamproject8.backend.models.Customer;
import com.teamproject8.backend.models.Order;
import com.teamproject8.backend.models.WaiterStaff;
import com.teamproject8.backend.models.enums.OrderStatus;
import com.teamproject8.backend.service.EndpointAccessService;
import com.teamproject8.backend.service.MenuItemService;
import com.teamproject8.backend.service.OrderService;
import com.teamproject8.backend.service.UserInfoService;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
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

  private final OrderMapper orderMapper;
  private final OrderService orderService;
  private final UserInfoService userInfoService;
  private final MenuItemService menuItemService;
  private final EndpointAccessService endpointAccessService;

  /**
   * Construct controller with injected dependencies.
   *
   * @param orderMapper OrderMapper dependency.
   * @param orderService OrderService dependency.
   * @param userInfoService UserInfoService dependency.
   * @param menuItemService MenuItemService dependency.
   * @param endpointAccessService EndpointAccessService dependency.
   */
  public OrderController(
      OrderMapper orderMapper,
      OrderService orderService,
      UserInfoService userInfoService,
      MenuItemService menuItemService,
      EndpointAccessService endpointAccessService
  ) {
    this.orderMapper = orderMapper;
    this.orderService = orderService;
    this.userInfoService = userInfoService;
    this.menuItemService = menuItemService;
    this.endpointAccessService = endpointAccessService;
  }

  /**
   * API endpoint to create an Order.
   *
   * @param order The order to be created.
   * @param authentication Authentication information.
   * @return Response status.
   */
  @PostMapping
  public ResponseEntity<OrderDto> create(
      @RequestBody Order order,
      Authentication authentication
  ) {
    if (!endpointAccessService.isStaff(authentication)) {
      Customer customer = endpointAccessService.getCustomer(authentication);
      order.setCustomer(customer);
    }
    orderService.updateOrderStatus(order, OrderStatus.ORDERED);
    return ResponseEntity.ok(
        orderMapper.toDto(orderService.add(order)));
  }

  /**
   * An endpoint to get the orders from the database.
   *
   * @return Response status.
   */
  @GetMapping
  public ResponseEntity<List<OrderDto>> getAll() {
    return ResponseEntity.ok(
        orderService.getAll()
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
  public ResponseEntity<OrderDto> updateStatus(
      @PathVariable Long id,
      @RequestBody Map<String, String> params
  ) {
    String statusName = params.get("status");
    return ResponseEntity.ok(orderMapper.toDto(
        orderService.updateOrderStatus(id, statusName)));
  }

  /**
   * API endpoint for adding/removing items from an order.
   *
   * @param orderId The id of the order the item is in.
   * @param params The id and quantity of the item being added.
   * @return Response status.
   */
  @PostMapping("/{orderId}/item")
  public ResponseEntity<OrderDto> setItem(
      @PathVariable Long orderId,
      @RequestBody Map<String, Long> params
  ) {
    Long menuItemId = params.get("itemId");
    Long quantity = params.get("quantity");
    return ResponseEntity.ok(orderMapper.toDto(
        orderService.setItem(orderId, menuItemId, quantity)));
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
  public ResponseEntity<OrderDto> createForCustomer(
      @PathVariable Long customerId,
      @RequestBody Map<String, Object> body,
      Authentication authentication
  ) {
    if (!endpointAccessService.isStaff(authentication)) {
      Customer customer = endpointAccessService.getCustomer(authentication);
      if (!customer.getId().equals(customerId)) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
      }
    }

    Customer customer = (Customer) userInfoService.get(customerId);

    Order order = new Order();
    order.setCustomer(customer);
    if (body.containsKey("tableNumber")) {
      order.setTableNumber(Long.valueOf(body.get("tableNumber").toString()));
    }
    List<Map<String, Object>> items = (List<Map<String, Object>>) body.get("items");
    for (Map<String, Object> itemMap : items) {
      Long itemId = Long.valueOf(itemMap.get("itemId").toString());
      Long quantity = Long.valueOf(itemMap.get("quantity").toString());
      order = orderService.setItem(order, itemId, quantity);
    }

    return ResponseEntity.ok(orderMapper.toDto(
        orderService.add(order)));
  }

  /**
   * API endpoint to assign a waiter to an order.
   *
   * @param orderId ID of the order.
   * @param waiterId ID of the waiter to assign.
   * @return Response with updated order.
   */
  @PatchMapping("/{orderId}/waiter/{waiterId}")
  public ResponseEntity<OrderDto> assignWaiter(
      @PathVariable Long orderId,
      @PathVariable Long waiterId
  ) {
    return ResponseEntity.ok(orderMapper.toDto(
        orderService.assignWaiter(orderId, waiterId)));
  }

  /**
   * API endpoint to assign a waiter to an order based on user of endpoint.
   *
   * @param orderId ID of the order.
   * @return Response with updated order.
   */
  @PatchMapping("/{orderId}/waiter")
  public ResponseEntity<OrderDto> assignWaiter(
      @PathVariable Long orderId,
      Authentication authentication
  ) {
    WaiterStaff waiter = endpointAccessService.getWaiter(authentication);
    return ResponseEntity.ok(orderMapper.toDto(
        orderService.assignWaiter(orderId, waiter.getId())));
  }

  /**
   * This is the endpoint used to update the note attached to an Order.
   *
   * @param id This is the id of the Order being updated.
   * @param params This contains the new String for the attribute to be updated to.
   * @return Response Status.
   */
  @PatchMapping("/{id}/note")
  public ResponseEntity<OrderDto> updateNote(
      @PathVariable Long id,
      @RequestBody Map<String, String> params,
      Authentication authentication
  ) {
    Order order = orderService.get(id);
    if (!endpointAccessService.isStaff(authentication)) {
      Customer customer = endpointAccessService.getCustomer(authentication);
      if (!order.getCustomer().getEmail().equals(customer.getEmail())) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
      }
    }
    return ResponseEntity.ok(orderMapper.toDto(
        orderService.updateNote(id, params.get("note"))));
  }
}
