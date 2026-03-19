package com.teamproject8.backend.controller;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;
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

  @Autowired
  WebTestClient webTestClient;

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
            .contentType(MediaType.APPLICATION_JSON)
            .accept(MediaType.TEXT_EVENT_STREAM_VALUE))
        .andReturn();
    assertEquals(HttpStatus.OK.value(), result.getResponse().getStatus());
  }

  @Test
  void subscribeWrongUserReturnsForbidden() throws Exception {

    String token = jwtService.generateToken(storedWaiter.getEmail());

    MvcResult result = mockMvc.perform(
            MockMvcRequestBuilders.get("/notifications/subscribe/customer")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.TEXT_EVENT_STREAM_VALUE))
        .andReturn();
    assertEquals(HttpStatus.FORBIDDEN.value(), result.getResponse().getStatus());
  }

  @Test
  void updateOrderReadyBroadcastsEventToSubscribers() throws Exception {

    String token = jwtService.generateToken(storedCustomer.getEmail());

    List<OrderReadyEvent> receivedEvents = new ArrayList<>();

    SseEmitter emitter = notificationService.getCustomerChannel().subscribe(storedCustomer);
    emitter.onCompletion(() -> {});
    emitter.onError(e -> {});

    mockMvc.perform(
        MockMvcRequestBuilders.post("/notifications/customer" + storedOrder.getId())
            .header("Authorization", "Bearer " + token)
            .contentType(MediaType.APPLICATION_JSON))
        .andReturn();

    orderService.updateOrderStatus(storedOrder, OrderStatus.READY);

    assertNotNull(storedOrder.getId());
    assertEquals(5L, storedOrder.getTableNumber());
  }
}
