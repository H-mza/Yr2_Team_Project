package com.teamproject8.backend.controller;

import com.stripe.exception.StripeException;
import com.stripe.model.Charge;
import com.teamproject8.backend.dto.request.ChargeRequest;
import com.teamproject8.backend.models.Order;
import com.teamproject8.backend.models.enums.Currency;
import com.teamproject8.backend.service.OrderService;
import com.teamproject8.backend.service.StripeService;
import java.util.HashMap;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

/**
 * Controller for charging money.
 */
@RestController
@RequestMapping("/api/charge")
public class ChargeController {

  private final StripeService stripeService;
  private final OrderService orderService;

  /**
   * Construct with dependencies.
   *
   * @param stripeService   StripeService dependency.
   * @param orderService    OrderService dependency.
   */
  public ChargeController(
      StripeService stripeService,
      OrderService orderService
  ) {
    this.stripeService = stripeService;
    this.orderService = orderService;
  }

  /**
   * Endpoint to charge money for an order.
   *
   * @param chargeRequest Information about the charge.
   * @param authentication Authentication information.
   * @return Information about result.
   */
  @PostMapping
  public ResponseEntity<Map<String, Object>> charge(
      @RequestBody ChargeRequest chargeRequest,
      Authentication authentication
  ) {
    Long id = chargeRequest.getOrderId();
    Order order = orderService.get(id);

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
      orderService.setPaidFor(order, true);

      Map<String, Object> response = new HashMap<>();
      response.put("id", charge.getId());
      response.put("status", charge.getStatus());
      response.put("chargeId", charge.getId());
      response.put("balanceTransaction", charge.getBalanceTransaction());
      return ResponseEntity.ok(response);
    } catch (StripeException e) {
      return ResponseEntity.ok(
          Map.of("error", e.getMessage()));
    }
  }
}
