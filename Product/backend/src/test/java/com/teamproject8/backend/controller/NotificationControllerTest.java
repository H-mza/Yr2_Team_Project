package com.teamproject8.backend.controller;

import com.teamproject8.backend.factory.UserFactory;
import com.teamproject8.backend.mapper.OrderMapper;
import com.teamproject8.backend.models.WaiterStaff;
import com.teamproject8.backend.service.JwtService;
import com.teamproject8.backend.service.OrderService;
import com.teamproject8.backend.dto.events.OrderReadyEvent;
import com.teamproject8.backend.models.Customer;
import com.teamproject8.backend.models.Order;
import com.teamproject8.backend.models.enums.OrderStatus;
import com.teamproject8.backend.repository.OrderRepository;
import com.teamproject8.backend.repository.UserInfoRepository;
import com.teamproject8.backend.service.NotificationService;
import com.teamproject8.backend.service.UserInfoService;
import java.lang.reflect.Field;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

/**
 * Tests for NotificationController SSE endpoints.
 */
@SpringBootTest(webEnvironment = RANDOM_PORT)
@AutoConfigureMockMvc()
public class NotificationControllerTest {

  @Autowired
  private MockMvc mockMvc;

  @Autowired
  private OrderRepository orderRepository;

  @Autowired
  private UserInfoRepository userInfoRepository;

  @Autowired
  private UserInfoService userInfoService;

  @Autowired
  private NotificationService notificationService;

  @Autowired
  private OrderService orderService;

  @Autowired
  private UserFactory userFactory;

  @Autowired
  private JwtService jwtService;

  @Autowired
  private OrderMapper orderMapper;

  private Order storedOrder;
  private Customer storedCustomer;
  private WaiterStaff storedWaiter;

  @BeforeEach
  void beforeEach() {
    orderRepository.deleteAll();
    userInfoRepository.deleteAll();

    Customer customer = userFactory.customer();
    customer.setName("Test Customer");
    customer.setEmail("testcustomer@example.com");
    customer.setPassword("Password123");
    storedCustomer = userInfoService.addUser(customer);

    WaiterStaff waiter = userFactory.waiter();
    waiter.setName("Test Waiter");
    waiter.setEmail("testwaiter@example.com");
    waiter.setPassword("Password123");
    storedWaiter = userInfoService.addUser(waiter);

    Order order = new Order();
    order.setTableNumber(5L);
    order.setStatus(OrderStatus.PREPARING);
    order.setCustomer(storedCustomer);
    order.setWaiter(storedWaiter);
    storedOrder = orderRepository.save(order);
  }

  @Test
  void subscribeReturnsEventStream() throws Exception {

    String token = jwtService.generateToken(storedCustomer.getEmail());

    MvcResult result = mockMvc.perform(
        MockMvcRequestBuilders.get("/notifications/subscribe/customer")
            .header("Authorization", "Bearer " + token)
            .accept(MediaType.TEXT_EVENT_STREAM_VALUE))
        .andReturn();

    assertEquals(HttpStatus.OK.value(), result.getResponse().getStatus());
  }

  @Test
  void updateOrderReadyBroadcastsEventToSubscribers() throws Exception {

    String token = jwtService.generateToken(storedCustomer.getEmail());

    MvcResult subscribeResult = mockMvc.perform(
        MockMvcRequestBuilders.get("/notifications/subscribe/customer")
            .header("Authorization", "Bearer " + token)
            .accept(MediaType.TEXT_EVENT_STREAM_VALUE))
        .andReturn();

    assertEquals(HttpStatus.OK.value(), subscribeResult.getResponse().getStatus());

    SseEmitter emitter = notificationService
        .getCustomerChannel()
        .subscribe(storedCustomer);
    SseEmitter spyEmitter = Mockito.spy(emitter);

    CopyOnWriteArrayList<OrderReadyEvent> receivedEvents = new CopyOnWriteArrayList<>();
    CountDownLatch latch = new CountDownLatch(1);

    Mockito.doAnswer(invocation -> {
      Object o = invocation.getArgument(0);
      if (o instanceof OrderReadyEvent event) {
        receivedEvents.add(event);
        latch.countDown();
      }
      return null;
    }).when(spyEmitter).send(Mockito.any(SseEmitter.SseEventBuilder.class));

    Field emittersField = notificationService.getCustomerChannel().getClass()
        .getDeclaredField("emitters");
    emittersField.setAccessible(true);
    Map<String, List<SseEmitter>> emittersMap =
        (Map<String, List<SseEmitter>>) emittersField.get(
            notificationService.getCustomerChannel());
    emittersMap.get(storedCustomer.getEmail()).clear();
    emittersMap.get(storedCustomer.getEmail()).add(spyEmitter);

    orderService.updateOrderStatus(storedOrder, OrderStatus.READY);

    // wait 1 second
    boolean eventReceived = latch.await(1, TimeUnit.SECONDS);

    assertTrue(eventReceived);
    assertEquals(1, receivedEvents.size());
    OrderReadyEvent event = receivedEvents.getFirst();
    assertEquals(storedOrder.getId(), event.orderDto().id());
    assertEquals(OrderStatus.READY, event.orderDto().status());
  }
}
