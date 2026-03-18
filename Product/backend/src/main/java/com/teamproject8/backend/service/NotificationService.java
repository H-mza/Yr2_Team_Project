package com.teamproject8.backend.service;

import com.teamproject8.backend.dto.events.OrderCancelledEvent;
import com.teamproject8.backend.dto.events.OrderCompleteEvent;
import com.teamproject8.backend.dto.events.OrderCreatedEvent;
import com.teamproject8.backend.dto.events.OrderDeliveredEvent;
import com.teamproject8.backend.dto.events.OrderPreparingEvent;
import com.teamproject8.backend.dto.events.OrderReadyEvent;
import java.io.IOException;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

/**
 * Manages SSE connections and broadcasts order-ready notifications to waiter clients.
 */
@Service
public class NotificationService {

  private final List<SseEmitter> emitters = new CopyOnWriteArrayList<>();

  /**
   * Registers a new SSE emitter for a waiter client.
   *
   * @return the registered SseEmitter
   */
  public SseEmitter subscribe() {
    SseEmitter emitter = new SseEmitter(Long.MAX_VALUE);
    emitters.add(emitter);
    emitter.onCompletion(() -> emitters.remove(emitter));
    emitter.onTimeout(() -> emitters.remove(emitter));
    emitter.onError(e -> emitters.remove(emitter));
    return emitter;
  }

  /**
   * Helper function to notify all listeners for a specific event.
   *
   * @param name Name of the event.
   * @param data Data to pass to listeners.
   */
  private void notify(String name, Object data) {
    for (SseEmitter emitter : emitters) {
      try {
        emitter.send(SseEmitter.event().name(name).data(data));
      } catch (IOException e) {
        emitters.remove(emitter);
      }
    }
  }

  /**
   * Broadcasts an order-created event to all listeners.
   *
   * @param event the order-created event to broadcast.
   */
  public void notifyOrderCreated(OrderCreatedEvent event) {
    notify("order-created", event);
  }

  /**
   * Broadcasts an order-preparing event to all listeners.
   *
   * @param event the order-preparing event to broadcast.
   */
  public void notifyOrderPreparing(OrderPreparingEvent event) {
    notify("order-preparing", event);
  }

  /**
   * Broadcasts an order-ready event to all listeners.
   *
   * @param event the order-ready event to broadcast.
   */
  public void notifyOrderReady(OrderReadyEvent event) {
    notify("order-ready", event);
  }

  /**
   * Broadcasts an order-delivered event to all listeners.
   *
   * @param event the order-delivered event to broadcast.
   */
  public void notifyOrderDelivered(OrderDeliveredEvent event) {
    notify("order-delivered", event);
  }

  /**
   * Broadcasts an order-cancelled event to all listeners.
   *
   * @param event the order-cancelled event to broadcast.
   */
  public void notifyOrderCancelled(OrderCancelledEvent event) {
    notify("order-cancelled", event);
  }

  /**
   * Broadcasts an order-complete event to all listeners.
   *
   * @param event the order-complete event to broadcast.
   */
  public void notifyOrderComplete(OrderCompleteEvent event) {
    notify("order-complete", event);
  }
}
