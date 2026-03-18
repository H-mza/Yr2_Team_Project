package com.teamproject8.backend.controller;

import com.teamproject8.backend.dto.events.OrderReadyEvent;
import com.teamproject8.backend.mapper.OrderMapper;
import com.teamproject8.backend.models.Order;
import com.teamproject8.backend.repository.OrderRepository;
import com.teamproject8.backend.service.EndpointAccessService;
import com.teamproject8.backend.service.NotificationService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

/**
 * API endpoint controller for real-time waiter notifications via SSE.
 */
@RestController
@RequestMapping("/notifications")
public class NotificationController {

  private final NotificationService notificationService;
  private final OrderRepository orderRepository;
  private final OrderMapper orderMapper;
  private final EndpointAccessService endpointAccessService;

  /**
   * Construct controller with injected dependencies.
   *
   * @param notificationService NotificationService dependency.
   * @param orderRepository OrderRepository dependency.
   * @param orderMapper OrderMapper dependency.
   * @param endpointAccessService EndpointAccessService dependency.
   */
  public NotificationController(
      NotificationService notificationService,
      OrderRepository orderRepository,
      OrderMapper orderMapper,
      EndpointAccessService endpointAccessService
  ) {
    this.notificationService = notificationService;
    this.orderRepository = orderRepository;
    this.orderMapper = orderMapper;
    this.endpointAccessService = endpointAccessService;
  }

  /**
   * SSE endpoint that waiter clients subscribe to for real-time notifications.
   *
   * @return SseEmitter stream.
   */
  @GetMapping(path = "/subscribe", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
  public SseEmitter subscribe() {
    return notificationService.subscribe();
  }

  /**
   * Endpoint for kitchen staff to notify waiters that an order is ready for delivery.
   *
   * @param orderId ID of the order that is ready.
   * @return 200 OK on success, 404 if order not found.
   */
  @PostMapping("/order-ready/{orderId}")
  public ResponseEntity<Void> notifyOrderReady(
      @PathVariable Long orderId,
      Authentication authentication
  ) {
    Order order = orderRepository.findById(orderId).orElse(null);
    if (order == null) {
      return ResponseEntity.notFound().build();
    }

    if (
        !endpointAccessService.isStaff(authentication)
            && !endpointAccessService.isMatchingCustomer(authentication, order.getCustomer())
    ) {
      return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
    }

    notificationService.notifyOrderReady(
        new OrderReadyEvent(orderMapper.toDto(order)));
    return ResponseEntity.ok().build();
  }
}
