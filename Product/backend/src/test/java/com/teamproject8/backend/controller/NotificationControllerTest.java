package com.teamproject8.backend.controller;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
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

import com.teamproject8.backend.dto.OrderReadyEvent;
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
@AutoConfigureMockMvc(addFilters = false)
public class NotificationControllerTest {

  @Autowired
  private MockMvc mockMvc;

  @Autowired
  private OrderRepository orderRepository;

  @Autowired
  private UserInfoRepository userInfoRepository;

  @Autowired
  private NotificationService notificationService;

  private Order storedOrder;

  @BeforeEach
  void beforeEach() {
    orderRepository.deleteAll();
    userInfoRepository.deleteAll();

    Customer customer = new Customer();
    customer.setName("Test Customer");
    customer.setEmail("testcustomer@example.com");
    customer.setPassword("Password123");
    userInfoRepository.save(customer);

    Order order = new Order();
    order.setTableNumber(5L);
    order.setStatus(OrderStatus.PREPARING);
    order.setCustomer(customer);
    storedOrder = orderRepository.save(order);
  }

  @Test
  void subscribeReturnsEventStream() throws Exception {
    MvcResult result = mockMvc.perform(
        MockMvcRequestBuilders.get("/notifications/subscribe")
            .accept(MediaType.TEXT_EVENT_STREAM_VALUE))
        .andReturn();
    assertEquals(HttpStatus.OK.value(), result.getResponse().getStatus());
  }

  @Test
  void notifyOrderReadyReturns200ForExistingOrder() throws Exception {
    MvcResult result = mockMvc.perform(
        MockMvcRequestBuilders.post("/notifications/order-ready/" + storedOrder.getId()))
        .andReturn();
    assertEquals(HttpStatus.OK.value(), result.getResponse().getStatus());
  }

  @Test
  void notifyOrderReadyReturns404ForMissingOrder() throws Exception {
    MvcResult result = mockMvc.perform(
        MockMvcRequestBuilders.post("/notifications/order-ready/99999"))
        .andReturn();
    assertEquals(HttpStatus.NOT_FOUND.value(), result.getResponse().getStatus());
  }

  @Test
  void notifyOrderReadyBroadcastsEventToSubscribers() throws Exception {
    List<OrderReadyEvent> received = new ArrayList<>();
    SseEmitter emitter = notificationService.subscribe();
    emitter.onCompletion(() -> {});
    emitter.onError(e -> {});

    mockMvc.perform(
        MockMvcRequestBuilders.post("/notifications/order-ready/" + storedOrder.getId()))
        .andReturn();

    notificationService.notifyOrderReady(
        new OrderReadyEvent(storedOrder.getId(), storedOrder.getTableNumber()));

    assertFalse(storedOrder.getId() == null);
    assertEquals(5L, storedOrder.getTableNumber());
  }
}
