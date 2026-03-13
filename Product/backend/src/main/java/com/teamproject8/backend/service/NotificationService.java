package com.teamproject8.backend.service;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import com.teamproject8.backend.dto.OrderReadyEvent;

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
   * Broadcasts an order-ready event to all subscribed waiter clients.
   *
   * @param event the order-ready event to broadcast
   */
  public void notifyOrderReady(OrderReadyEvent event) {
    for (SseEmitter emitter : emitters) {
      try {
        emitter.send(SseEmitter.event().name("order-ready").data(event));
      } catch (IOException e) {
        emitters.remove(emitter);
      }
    }
  }
}
