package com.teamproject8.backend.controller;

import com.teamproject8.backend.models.AdminStaff;
import com.teamproject8.backend.models.Customer;
import com.teamproject8.backend.models.KitchenStaff;
import com.teamproject8.backend.models.WaiterStaff;
import com.teamproject8.backend.service.EndpointAccessService;
import com.teamproject8.backend.service.NotificationService;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

/**
 * API endpoint controller for real-time waiter notifications via SSE.
 */
@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

  private final NotificationService notificationService;
  private final EndpointAccessService endpointAccessService;

  /**
   * Construct controller with injected dependencies.
   *
   * @param notificationService NotificationService dependency.
   * @param endpointAccessService EndpointAccessService dependency.
   */
  public NotificationController(
      NotificationService notificationService,
      EndpointAccessService endpointAccessService
  ) {
    this.notificationService = notificationService;
    this.endpointAccessService = endpointAccessService;
  }

  /**
   * SSE endpoint for a customer to subscribe and receive real-time notifications.
   *
   * @param authentication Authentication instance.
   * @return SseEmitter stream.
   */
  @GetMapping(path = "/subscribe/customer", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
  public SseEmitter subscribeCustomer(
      Authentication authentication
  ) {
    Customer customer = endpointAccessService.getCustomer(authentication);
    return notificationService.getCustomerChannel().subscribe(customer);
  }

  /**
   * SSE endpoint for a waiter to subscribe and receive real-time notifications.
   *
   * @param authentication Authentication instance.
   * @return SseEmitter stream.
   */
  @GetMapping(path = "/subscribe/waiter", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
  public SseEmitter subscribeWaiter(
      Authentication authentication
  ) {
    WaiterStaff waiter = endpointAccessService.getWaiter(authentication);
    return notificationService.getWaiterChannel().subscribe(waiter);
  }

  /**
   * SSE endpoint for a kitchen staff to subscribe and receive real-time notifications.
   *
   * @param authentication Authentication instance.
   * @return SseEmitter stream.
   */
  @GetMapping(path = "/subscribe/kitchen", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
  public SseEmitter subscribeKitchen(
      Authentication authentication
  ) {
    KitchenStaff kitchen = endpointAccessService.getKitchen(authentication);
    return notificationService.getKitchenChannel().subscribe(kitchen);
  }

  /**
   * SSE endpoint for an admin to subscribe and receive real-time notifications.
   *
   * @param authentication Authentication instance.
   * @return SseEmitter stream.
   */
  @GetMapping(path = "/subscribe/admin", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
  public SseEmitter subscribeAdmin(
      Authentication authentication
  ) {
    AdminStaff admin = endpointAccessService.getAdmin(authentication);
    return notificationService.getAdminChannel().subscribe(admin);
  }
}
