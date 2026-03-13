package com.teamproject8.backend.controller;

import com.teamproject8.backend.dto.OrderDto;
import com.teamproject8.backend.mapper.OrderMapper;
import com.teamproject8.backend.models.Customer;
import com.teamproject8.backend.models.UserInfo;
import com.teamproject8.backend.repository.UserInfoRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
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

  private final UserInfoRepository userInfoRepository;

  private final OrderMapper orderMapper;

  /**
   * Construct controller with injected dependencies.
   *
   * @param userInfoRepository UserInfoRepository dependency.
   * @param orderMapper        OrderMapper dependency.
   */
  public CustomerController(
      UserInfoRepository userInfoRepository,
      OrderMapper orderMapper
  ) {
    this.userInfoRepository = userInfoRepository;
    this.orderMapper = orderMapper;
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
    Optional<UserInfo> user = userInfoRepository.findById(id);

    // User doesn't exist.
    if (user.isEmpty()) {
      return ResponseEntity.notFound().build();
    }
    // User is not a customer.
    if (!(user.get() instanceof Customer customer)) {
      return ResponseEntity.badRequest().build();
    }

    // Restrict customer access to only their own orders.
    boolean isStaff = authentication.getAuthorities().stream()
        .anyMatch(a -> List.of("ROLE_WAITER", "ROLE_KITCHEN", "ROLE_ADMIN")
            .contains(a.getAuthority()));

    if (!isStaff) {
      UserDetails userDetails = (UserDetails) authentication.getPrincipal();
      if (!customer.getEmail().equals(userDetails.getUsername())) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
      }
    }

    return ResponseEntity.ok(customer.getOrders()
        .stream()
        .map(orderMapper::toDto)
        .toList()
    );
  }
}
