package com.teamproject8.backend.controller;

import com.stripe.exception.StripeException;
import com.stripe.model.Charge;
import com.teamproject8.backend.models.ChargeRequest;
import com.teamproject8.backend.models.Order;
import com.teamproject8.backend.models.enums.Currency;
import com.teamproject8.backend.models.enums.OrderStatus;
import com.teamproject8.backend.repository.OrderRepository;
import com.teamproject8.backend.service.OrderService;
import com.teamproject8.backend.service.StripeService;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.server.ResponseStatusException;

/**
 * Controller for charging money.
 */
@Controller
@RequestMapping("/charge")
public class ChargeController {

  private final StripeService stripeService;
  private final OrderService orderService;
  private final OrderRepository orderRepository;

  /**
   * Construct with dependencies.
   *
   * @param stripeService   StripeService dependency.
   * @param orderService    OrderService dependency.
   * @param orderRepository OrderRepository dependency.
   */
  public ChargeController(
      StripeService stripeService,
      OrderService orderService,
      OrderRepository orderRepository) {
    this.stripeService = stripeService;
    this.orderService = orderService;
    this.orderRepository = orderRepository;
  }

  /**
   * Endpoint to charge money for an order.
   *
   * @param chargeRequest  Information about the charge.
   * @param model          UI model to display to customer.
   * @param authentication Authentication information.
   * @return UI model template type.
   */
  @PostMapping
  public String charge(
      @RequestBody ChargeRequest chargeRequest,
      Model model,
      Authentication authentication) {

    Long id = chargeRequest.getOrderId();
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

    chargeRequest.setDescription("Order ID: " + id);
    chargeRequest.setCurrency(Currency.gbp);

    try {
      Charge charge = stripeService.charge(chargeRequest);
      model.addAttribute("id", charge.getId());
      model.addAttribute("status", charge.getStatus());
      model.addAttribute("chargeId", charge.getId());
      model.addAttribute("balanceTransaction", charge.getBalanceTransaction());

      orderService.updateOrderStatus(order, OrderStatus.COMPLETE);
    } catch (StripeException e) {
      model.addAttribute("error", e.getMessage());
    }

    return "result";
  }
}
