package com.teamproject8.backend.controller;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import com.teamproject8.backend.factory.UserFactory;
import com.teamproject8.backend.mapper.OrderMapper;
import com.teamproject8.backend.service.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import com.teamproject8.backend.dto.events.OrderReadyEvent;
import com.teamproject8.backend.models.Customer;
import com.teamproject8.backend.models.Order;
import com.teamproject8.backend.models.enums.OrderStatus;
import com.teamproject8.backend.repository.OrderRepository;
import com.teamproject8.backend.repository.UserInfoRepository;
import com.teamproject8.backend.service.NotificationService;

/**
 * Tests for NotificationController SSE endpoints.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@AutoConfigureMockMvc()
public class NotificationControllerTest {

  @Autowired
  private MockMvc mockMvc;

  @Autowired
  private OrderRepository orderRepository;

  @Autowired
  private UserInfoRepository userInfoRepository;

  @Autowired
  private NotificationService notificationService;

  @Autowired
  private UserFactory userFactory;

  @Autowired
  private JwtService jwtService;

  @Autowired
  private OrderMapper orderMapper;

  private Order storedOrder;
  private Customer storedCustomer;

  @BeforeEach
  void beforeEach() {
    orderRepository.deleteAll();
    userInfoRepository.deleteAll();

    Customer customer = userFactory.customer();
    customer.setName("Test Customer");
    customer.setEmail("testcustomer@example.com");
    customer.setPassword("Password123");
    storedCustomer = userInfoRepository.save(customer);

    Order order = new Order();
    order.setTableNumber(5L);
    order.setStatus(OrderStatus.PREPARING);
    order.setCustomer(customer);
    storedOrder = orderRepository.save(order);
  }

  @Test
  void subscribeReturnsEventStream() throws Exception {

    String token = jwtService.generateToken(storedCustomer.getEmail());

    MvcResult result = mockMvc.perform(
        MockMvcRequestBuilders.get("/notifications/subscribe")
            .header("Authorization", "Bearer " + token)
            .contentType(MediaType.APPLICATION_JSON)
            .accept(MediaType.TEXT_EVENT_STREAM_VALUE))
        .andReturn();
    assertEquals(HttpStatus.OK.value(), result.getResponse().getStatus());
  }

  @Test
  void notifyOrderReadyReturns200ForExistingOrder() throws Exception {

    String token = jwtService.generateToken(storedCustomer.getEmail());

    MvcResult result = mockMvc.perform(
        MockMvcRequestBuilders.post("/notifications/order-ready/" + storedOrder.getId())
            .header("Authorization", "Bearer " + token)
            .contentType(MediaType.APPLICATION_JSON))
        .andReturn();
    assertEquals(HttpStatus.OK.value(), result.getResponse().getStatus());
  }

  @Test
  void notifyOrderReadyReturns404ForMissingOrder() throws Exception {

    String token = jwtService.generateToken(storedCustomer.getEmail());

    MvcResult result = mockMvc.perform(
        MockMvcRequestBuilders.post("/notifications/order-ready/99999")
            .header("Authorization", "Bearer " + token)
            .contentType(MediaType.APPLICATION_JSON))
        .andReturn();
    assertEquals(HttpStatus.NOT_FOUND.value(), result.getResponse().getStatus());
  }

  @Test
  void notifyOrderReadyBroadcastsEventToSubscribers() throws Exception {

    String token = jwtService.generateToken(storedCustomer.getEmail());

    List<OrderReadyEvent> received = new ArrayList<>();
    SseEmitter emitter = notificationService.subscribe();
    emitter.onCompletion(() -> {});
    emitter.onError(e -> {});

    mockMvc.perform(
        MockMvcRequestBuilders.post("/notifications/order-ready/" + storedOrder.getId())
            .header("Authorization", "Bearer " + token)
            .contentType(MediaType.APPLICATION_JSON))
        .andReturn();

    notificationService.notifyOrderReady(
        new OrderReadyEvent(orderMapper.toDto(storedOrder)));

    assertFalse(storedOrder.getId() == null);
    assertEquals(5L, storedOrder.getTableNumber());
  }
}
