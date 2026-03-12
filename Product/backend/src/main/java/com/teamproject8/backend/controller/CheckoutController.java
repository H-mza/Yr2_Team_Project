package com.teamproject8.backend.controller;

import com.teamproject8.backend.models.Customer;
import com.teamproject8.backend.models.Order;
import com.teamproject8.backend.models.enums.Currency;
import com.teamproject8.backend.models.enums.OrderStatus;
import com.teamproject8.backend.repository.OrderRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.server.ResponseStatusException;
import java.util.Objects;
import java.util.Optional;

/**
 * Controller to get a Stripe checkout form for an order.
 */
@Controller
public class CheckoutController {

  @Value("${stripe.public-key}")
  private String stripePublicKey;

  private final OrderRepository orderRepository;

  /**
   * Construct with dependencies.
   *
   * @param orderRepository OrderRepository dependency.
   */
  public CheckoutController(OrderRepository orderRepository) {
    this.orderRepository = orderRepository;
  }

  /**
   * Endpoint to get a Stripe checkout form for an order.
   *
   * @param id ID of order.
   * @param model UI model for form.
   * @param authentication Authentication information.
   * @return "checkout" form template.
   */
  @GetMapping("/checkout/{id}")
  public String checkout(@PathVariable Long id, Model model, Authentication authentication) {

    Order order = orderRepository.findById(id)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found"));

    if (order.getStatus().equals(OrderStatus.CANCELLED)) {
      throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Order is cancelled");
    }
    if (order.getStatus().equals(OrderStatus.COMPLETE)) {
      throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Order is complete");
    }

    boolean isCustomer = authentication.getAuthorities().stream()
        .anyMatch(a -> a.getAuthority().equals("ROLE_CUSTOMER"));
    if (!isCustomer) {
      throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Not a customer");
    }

    Customer customer = (Customer) authentication.getPrincipal();
    if (!customer.getEmail().equals(order.getCustomer().getEmail())) {
      throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Customer mismatch");
    }

    Double price = order.getPrice();

    model.addAttribute("stripePublicKey", stripePublicKey);
    model.addAttribute("amount", price);
    model.addAttribute("currency", Currency.GBP);

    return "checkout";
  }
}
