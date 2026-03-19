package com.teamproject8.backend.service;

import com.teamproject8.backend.factory.UserFactory;
import com.teamproject8.backend.models.Customer;
import com.teamproject8.backend.models.Order;
import com.teamproject8.backend.models.enums.OrderStatus;
import com.teamproject8.backend.repository.OrderRepository;
import com.teamproject8.backend.sse.SseChannel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import static org.junit.jupiter.api.Assertions.*;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Unit tests for NotificationService.
 */
@SpringBootTest
class NotificationServiceTest {

  @Autowired
  private NotificationService notificationService;

  @Autowired
  private JwtService jwtService;
  @Autowired
  private UserInfoService userInfoService;
  @Autowired
  private UserFactory userFactory;

  @Autowired
  private OrderRepository orderRepository;
  @Autowired
  private OrderService orderService;

  private Customer customer;
  private Order order;

  @BeforeEach
  void beforeEach() {
    customer = userInfoService.addUser(
        userFactory.customer(
            null,
            "Name",
            "customer@example.com",
            "Password123"
        )
    );

    order = new Order();
    order.setStatus(OrderStatus.ORDERED);
    order.setCustomer(customer);
    order = orderRepository.save(order);
  }

  @Test
  void sendsEventToSubscribers() throws Exception {
    // notification is sent to subscribers
    SseEmitter mockEmitter = Mockito.mock(SseEmitter.class);

    SseChannel<Customer> channel = notificationService.getCustomerChannel();
    Field field = SseChannel.class.getDeclaredField("emitters");
    field.setAccessible(true);
    Map<String, List<SseEmitter>> emittersMap =
        (Map<String, List<SseEmitter>>) field.get(channel);
    emittersMap.computeIfAbsent(customer.getEmail(), k ->
            new java.util.concurrent.CopyOnWriteArrayList<>())
        .add(mockEmitter);

    orderService.updateOrderStatus(order, OrderStatus.READY);

    Mockito.verify(mockEmitter, Mockito.timeout(1000))
        .<SseEmitter.SseEventBuilder>send(Mockito.argThat(
            (SseEmitter.SseEventBuilder event) -> event != null
                && event.toString().contains("order-ready")));
  }

//  @Test
//  void handlesMultipleSubscribers() {
//    // notification works with multiple subscribers
//
//    NotificationService service = new NotificationService();
//
//    service.subscribe();
//    service.subscribe();
//
//    OrderCreatedEvent event = new OrderCreatedEvent(1L, 5L);
//
//    assertDoesNotThrow(() -> service.notifyOrderCreated(event));
//  }

//  @Test
//  void handlesNoSubscribers() {
//    // no error when no subscribers
//
//    NotificationService service = new NotificationService();
//
//    OrderCreatedEvent event = new OrderCreatedEvent(1L, 5L);
//
//    assertDoesNotThrow(() -> service.notifyOrderCreated(event));
//  }
}
