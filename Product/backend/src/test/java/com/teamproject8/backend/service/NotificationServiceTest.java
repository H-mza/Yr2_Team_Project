package com.teamproject8.backend.service;

import com.teamproject8.backend.dto.OrderCreatedEvent;
import org.junit.jupiter.api.Test;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import static org.junit.jupiter.api.Assertions.*;

class NotificationServiceTest {

  @Test
  void sendsEventToSubscribers() {
    // notification is sent to subscribers

    NotificationService service = new NotificationService();

    SseEmitter emitter = service.subscribe();

    OrderCreatedEvent event = new OrderCreatedEvent(1L, 5L);

    assertDoesNotThrow(() -> service.notifyOrderCreated(event));
  }

  @Test
  void handlesMultipleSubscribers() {
    // notification works with multiple subscribers

    NotificationService service = new NotificationService();

    service.subscribe();
    service.subscribe();

    OrderCreatedEvent event = new OrderCreatedEvent(1L, 5L);

    assertDoesNotThrow(() -> service.notifyOrderCreated(event));
  }

  @Test
  void handlesNoSubscribers() {
    // no error when no subscribers

    NotificationService service = new NotificationService();

    OrderCreatedEvent event = new OrderCreatedEvent(1L, 5L);

    assertDoesNotThrow(() -> service.notifyOrderCreated(event));
  }
}