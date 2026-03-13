package com.teamproject8.backend.controller;

import com.teamproject8.backend.models.Order;
import com.teamproject8.backend.models.enums.Currency;
import com.teamproject8.backend.models.enums.OrderStatus;
import com.teamproject8.backend.repository.OrderRepository;
import com.teamproject8.backend.service.OrderService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.server.ResponseStatusException;

/**
 * Controller to get a Stripe checkout form for an order.
 */
@Controller
@RequestMapping("/checkout")
public class CheckoutController {

  @Value("${stripe.public-key}")
  private String stripePublicKey;

  private final OrderService orderService;
  private final OrderRepository orderRepository;

  /**
   * Construct with dependencies.
   *
   * @param orderService OrderService dependency.
   * @param orderRepository OrderRepository dependency.
   */
  public CheckoutController(
      OrderRepository orderRepository,
      OrderService orderService) {
    this.orderRepository = orderRepository;
    this.orderService = orderService;
  }

  /**
   * Endpoint to get a Stripe checkout form for an order.
   *
   * @param id ID of order.
   * @param model UI model for form.
   * @param authentication Authentication information.
   * @return "checkout" form template.
   */
  @GetMapping("/{id}")
  public String checkout(
      @PathVariable Long id,
      Model model,
      Authentication authentication
  ) {
    Order order = orderRepository.findById(id)
        .orElseThrow(() -> new ResponseStatusException(
            HttpStatus.NOT_FOUND, "Order not found"));

    if (!orderService.canOrderBePaid(order)) {
      throw new ResponseStatusException(
          HttpStatus.NOT_FOUND, "Order cannot be paid for");
    }

    String email = authentication.getName();
    if (!order.getCustomer().getEmail().equals(email)) {
      throw new ResponseStatusException(
          HttpStatus.FORBIDDEN, "Customer mismatch");
    }

    Double price = order.getPrice() * 100; // Convert to smallest unit.

    model.addAttribute("stripePublicKey", stripePublicKey);
    model.addAttribute("amount", price);
    model.addAttribute("currency", Currency.gbp);

    return "checkout";
  }
}
