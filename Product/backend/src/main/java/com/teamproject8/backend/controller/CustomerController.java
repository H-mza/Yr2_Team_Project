package com.teamproject8.backend.controller;

import com.teamproject8.backend.dto.OrderDto;
import com.teamproject8.backend.mapper.OrderMapper;
import com.teamproject8.backend.models.Customer;
import com.teamproject8.backend.models.UserInfo;
import com.teamproject8.backend.repository.UserInfoRepository;
import com.teamproject8.backend.service.CustomerService;
import com.teamproject8.backend.service.EndpointAccessService;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * API endpoint controller for customer.
 */
@RestController
@RequestMapping("/api/customer")
public class CustomerController {

  private final OrderMapper orderMapper;
  private final EndpointAccessService endpointAccessService;
  private final CustomerService customerService;

  /**
   * Construct controller with injected dependencies.
   *
   * @param userInfoRepository    UserInfoRepository dependency.
   * @param orderMapper           OrderMapper dependency.
   * @param endpointAccessService EndpointAccessService dependency.
   */
  public CustomerController(
      OrderMapper orderMapper,
      EndpointAccessService endpointAccessService, CustomerService customerService) {
    this.orderMapper = orderMapper;
    this.endpointAccessService = endpointAccessService;
    this.customerService = customerService;
  }

  /**
   * Get all orders for a customer by ID.
   *
   * @param id             ID of customer.
   * @param authentication Authentication information.
   * @return List of customer's orders.
   */
  @GetMapping("/{id}/orders")
  public ResponseEntity<List<OrderDto>> getOrders(
      @PathVariable Long id,
      Authentication authentication
  ) {
    if (!endpointAccessService.isStaff(authentication)) {
      Customer authCustomer = endpointAccessService.getCustomer(authentication);

      if (!authCustomer.getId().equals(id)) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
      }
    }

    try {
      return ResponseEntity.ok(
          customerService.getOrdersByCustomerId(id)
              .stream()
              .map(orderMapper::toDto)
              .toList()
      );
  } catch (NoSuchElementException e) {
      return ResponseEntity.notFound().build();
  }
}
}
