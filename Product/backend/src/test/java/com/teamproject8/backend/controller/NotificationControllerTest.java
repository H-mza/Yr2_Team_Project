package com.teamproject8.backend.controller;

import com.teamproject8.backend.dto.SseDto;
import com.teamproject8.backend.factory.UserFactory;
import com.teamproject8.backend.mapper.OrderMapper;
import com.teamproject8.backend.models.WaiterStaff;
import com.teamproject8.backend.service.JwtService;
import com.teamproject8.backend.service.OrderService;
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
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import tools.jackson.databind.ObjectMapper;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

/**
 * Tests for NotificationController SSE endpoints.
 */
@SpringBootTest(webEnvironment = RANDOM_PORT)
@AutoConfigureMockMvc()
@Transactional
@ActiveProfiles("test")
public class NotificationControllerTest {

  @Autowired
  private MockMvc mockMvc;
  @Autowired
  private ObjectMapper objectMapper;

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

  private final String URL = "/api/notifications";

  @BeforeEach
  void beforeEach() {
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
        MockMvcRequestBuilders.get(URL + "/subscribe/customer")
            .header("Authorization", "Bearer " + token)
            .accept(MediaType.TEXT_EVENT_STREAM_VALUE))
        .andReturn();

    assertEquals(HttpStatus.OK.value(), result.getResponse().getStatus());
  }

  @Test
  void updateOrderReadyBroadcastsEventToSubscribers() throws Exception {

    String token = jwtService.generateToken(storedCustomer.getEmail());

    MvcResult action = mockMvc.perform(
        MockMvcRequestBuilders.get(URL + "/subscribe/customer")
            .header("Authorization", "Bearer " + token)
            .accept(MediaType.TEXT_EVENT_STREAM_VALUE))
        .andReturn();

    assertEquals(HttpStatus.OK.value(), action.getResponse().getStatus());

    orderService.updateOrderStatus(storedOrder, OrderStatus.READY);

    // Remove "data:"
    SseDto event = objectMapper.readValue(
        action.getResponse().getContentAsString().substring(5), SseDto.class);

    assertEquals(OrderStatus.READY, event.orderDto().status());
    assertEquals("order-ready", event.eventName());
  }

  @Test
  void assignWaiterBroadcastsEventToSubscribers() throws Exception {

    String token = jwtService.generateToken(storedCustomer.getEmail());

    MvcResult action = mockMvc.perform(
            MockMvcRequestBuilders.get(URL + "/subscribe/customer")
                .header("Authorization", "Bearer " + token)
                .accept(MediaType.TEXT_EVENT_STREAM_VALUE))
        .andReturn();

    assertEquals(HttpStatus.OK.value(), action.getResponse().getStatus());

    orderService.assignWaiter(storedOrder.getId(), storedWaiter.getId());

    // Remove "data:"
    SseDto event = objectMapper.readValue(
        action.getResponse().getContentAsString().substring(5), SseDto.class);

    assertEquals(storedWaiter.getId(), event.orderDto().waiter().getId());
    assertEquals("waiter-assigned", event.eventName());
  }
}
