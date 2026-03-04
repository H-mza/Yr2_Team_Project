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
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * API endpoint controller for customer.
 */
@RestController
@RequestMapping("/customer")
public class CustomerController {

  private final UserInfoRepository userInfoRepository;
  private final OrderRepository orderRepository;

  private final OrderMapper orderMapper;

  /**
   * Construct controller with injected dependencies.
   *
   * @param userInfoRepository UserInfoRepository dependency.
   * @param orderRepository OrderRepository dependency.
   * @param orderMapper OrderMapper dependency.
   */
  public CustomerController(
      UserInfoRepository userInfoRepository,
      OrderRepository orderRepository,
      OrderMapper orderMapper
  ) {
    this.userInfoRepository = userInfoRepository;
    this.orderRepository = orderRepository;
    this.orderMapper = orderMapper;
  }

  @GetMapping("/{id}/orders")
  public ResponseEntity<List<OrderDto>> getOrders(
      @PathVariable Long id
  ) {
    Optional<UserInfo> user = userInfoRepository.findById(id);
    if (user.isEmpty()) {
      return ResponseEntity.notFound().build();
    }
    Customer customer = (Customer) user.get();
    return ResponseEntity.ok(customer.getOrders()
        .stream()
        .map(orderMapper::toDto)
        .toList()
    );
  }
}
