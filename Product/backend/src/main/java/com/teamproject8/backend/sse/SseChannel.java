package com.teamproject8.backend.sse;

import com.teamproject8.backend.models.UserInfo;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

/**
 * SSE channel for a UserInfo subclass.
 */
public class SseChannel<T extends UserInfo> {

  private final Map<String, List<SseEmitter>> emitters = new ConcurrentHashMap<>();

  /**
   * Subscribe a user to this channel.
   *
   * @param user UserInfo instance.
   * @return New SseEmitter instance.
   */
  public SseEmitter subscribe(T user) {
    String key = user.getEmail();

    emitters.putIfAbsent(key, new CopyOnWriteArrayList<>());
    List<SseEmitter> userEmitters = emitters.get(key);

    SseEmitter emitter = new SseEmitter(Long.MAX_VALUE);
    userEmitters.add(emitter);

    emitter.onCompletion(() -> remove(user, emitter));
    emitter.onTimeout(() -> remove(user, emitter));
    emitter.onError(e -> remove(user, emitter));

    return emitter;
  }

  /**
   * Notify a specific user.
   *
   * @param user The user to notify.
   * @param eventName Name of the event.
   * @param data Data to pass to the listeners.
   */
  public void notify(T user, String eventName, Object data) {
    String key = user.getEmail();

    List<SseEmitter> userEmitters = emitters.get(key);
    if (userEmitters == null) {
      return;
    }

    for (SseEmitter emitter : userEmitters) {
      try {
        emitter.send(SseEmitter.event().name(eventName).data(data));
      } catch (IOException e) {
        emitter.complete();
        remove(user, emitter);
      }
    }
  }

  /**
   * Notify all types of this user.
   *
   * @param eventName Name of the event.
   * @param data Data to pass to the listeners.
   */
  public void notifyAll(String eventName, Object data) {
    for (Map.Entry<String, List<SseEmitter>> entry : emitters.entrySet()) {

      List<SseEmitter> userEmitters = entry.getValue();
      if (userEmitters == null) {
        continue;
      }

      for (SseEmitter emitter : userEmitters) {
        try {
          emitter.send(SseEmitter.event().name(eventName).data(data));
        } catch (IOException e) {
          emitter.complete();
          userEmitters.remove(emitter);
        }
      }

      if (userEmitters.isEmpty()) {
        emitters.remove(entry.getKey());
      }
    }
  }

  /**
   * Remove an emitter for a user.
   *
   * @param user The user.
   * @param emitter The SseEmitter to remove.
   */
  private void remove(T user, SseEmitter emitter) {
    String key = user.getEmail();

    List<SseEmitter> list = emitters.get(key);
    if (list == null) {
      return;
    }

    list.remove(emitter);
    if (list.isEmpty()) {
      emitters.remove(key);
    }
  }
}
