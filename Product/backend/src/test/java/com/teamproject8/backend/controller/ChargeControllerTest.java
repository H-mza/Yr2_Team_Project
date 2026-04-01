package com.teamproject8.backend.controller;

import com.teamproject8.backend.factory.UserFactory;
import com.teamproject8.backend.dto.request.ChargeRequest;
import com.teamproject8.backend.models.Customer;
import com.teamproject8.backend.models.MenuItem;
import com.teamproject8.backend.models.Order;
import com.teamproject8.backend.models.WaiterStaff;
import com.teamproject8.backend.models.enums.Currency;
import com.teamproject8.backend.models.enums.OrderStatus;
import com.teamproject8.backend.repository.MenuItemRepository;
import com.teamproject8.backend.repository.OrderMenuItemRepository;
import com.teamproject8.backend.repository.OrderRepository;
import com.teamproject8.backend.repository.UserInfoRepository;
import com.teamproject8.backend.service.JwtService;
import com.teamproject8.backend.service.OrderService;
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
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for ChargeController.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@AutoConfigureMockMvc()
@Transactional
@ActiveProfiles("test")
public class ChargeControllerTest {

  @Autowired
  private ObjectMapper objectMapper;

  @Autowired
  private MockMvc mockMvc;

  @Autowired
  private JwtService jwtService;
  @Autowired
  private OrderService orderService;

  @Autowired
  private OrderRepository orderRepository;
  @Autowired
  private MenuItemRepository menuItemRepository;
  @Autowired
  private OrderMenuItemRepository omiRepository;
  @Autowired
  private UserInfoRepository userInfoRepository;

  @Autowired
  private UserFactory userFactory;

  private Customer storedCustomer;
  private Order storedOrder;
  private Order storedCancelledOrder;
  private Order storedPaidForOrder;
  private Customer unallowedCustomer;
  private WaiterStaff storedWaiter;

  private final String URL = "/api/charge";

  @BeforeEach
  void beforeEach() {
    storedCustomer = userFactory.customer(
        null,
        "Name",
        "name@example.com",
        "Password1234"
    );
    storedCustomer = userInfoRepository.save(storedCustomer);

    storedOrder = new Order(
        null,
        storedCustomer,
        null,
        1L,
        OrderStatus.ORDERED
    );
    MenuItem item = menuItemRepository.save(new MenuItem(null, "Name", "Desc", 1200L, 1000L, 10L));
    storedOrder = orderRepository.save(storedOrder);
    storedOrder = orderService.setItem(storedOrder.getId(), item.getId(), 1L);

    storedCancelledOrder = new Order(
        null,
        storedCustomer,
        null,
        1L,
        OrderStatus.CANCELLED
    );
    storedCancelledOrder = orderRepository.save(storedCancelledOrder);

    storedPaidForOrder = new Order(
        null,
        storedCustomer,
        null,
        1L,
        OrderStatus.COMPLETE
    );
    storedPaidForOrder.setPaidFor(true);
    storedPaidForOrder = orderRepository.save(storedPaidForOrder);

    storedCustomer.getOrders().add(storedOrder);
    storedCustomer.getOrders().add(storedCancelledOrder);
    storedCustomer.getOrders().add(storedPaidForOrder);
    storedCustomer = userInfoRepository.save(storedCustomer);

    unallowedCustomer = userInfoRepository.save(
        userFactory.customer(
            null,
            "Name2",
            "name2@example.com",
            "Password1234"
        )
    );

    storedWaiter = userFactory.waiter(
        null,
        "StaffName",
        "waiter@example.com",
        "Password123",
        true
    );
    storedWaiter = userInfoRepository.save(storedWaiter);
  }

  @Test
  void charge_NonexistentOrder_ThrowsNotFound() throws Exception {

    String token = jwtService.generateToken(storedCustomer.getEmail());

    ChargeRequest request = new ChargeRequest();
    request.setAmount(1000L);
    request.setCurrency(Currency.gbp);
    request.setDescription("Valid charge");
    request.setStripeToken("tok_visa");
    request.setOrderId(123131313L); // ID doesn't exist

    MvcResult action = mockMvc
        .perform(MockMvcRequestBuilders.post(URL)
            .header("Authorization", "Bearer " + token)
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(request))
            .accept(MediaType.APPLICATION_JSON)).andReturn();

    assertEquals(HttpStatus.NOT_FOUND.value(), action.getResponse().getStatus());
  }

  @Test
  void charge_CancelledOrder_ThrowsNotFound() throws Exception {

    String token = jwtService.generateToken(storedCustomer.getEmail());

    ChargeRequest request = new ChargeRequest();
    request.setAmount(1000L);
    request.setCurrency(Currency.gbp);
    request.setDescription("Valid charge");
    request.setStripeToken("tok_visa");
    request.setOrderId(storedCancelledOrder.getId());

    MvcResult action = mockMvc
        .perform(MockMvcRequestBuilders.post(URL)
            .header("Authorization", "Bearer " + token)
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(request))
            .accept(MediaType.APPLICATION_JSON)).andReturn();

    assertEquals(HttpStatus.NOT_FOUND.value(), action.getResponse().getStatus());
  }

  @Test
  void charge_PaidForOrder_ThrowsNotFound() throws Exception {

    String token = jwtService.generateToken(storedCustomer.getEmail());

    ChargeRequest request = new ChargeRequest();
    request.setAmount(1000L);
    request.setCurrency(Currency.gbp);
    request.setDescription("Valid charge");
    request.setStripeToken("tok_visa");
    request.setOrderId(storedPaidForOrder.getId());

    MvcResult action = mockMvc
        .perform(MockMvcRequestBuilders.post(URL)
            .header("Authorization", "Bearer " + token)
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(request))
            .accept(MediaType.APPLICATION_JSON)).andReturn();

    assertEquals(HttpStatus.NOT_FOUND.value(), action.getResponse().getStatus());
  }

  @Test
  void charge_NotCustomer_ThrowsForbidden() throws Exception {

    String token = jwtService.generateToken(storedWaiter.getEmail());

    ChargeRequest request = new ChargeRequest();
    request.setAmount(storedOrder.getPrice());
    request.setCurrency(Currency.gbp);
    request.setDescription("Valid charge");
    request.setStripeToken("tok_visa");
    request.setOrderId(storedOrder.getId());

    MvcResult action = mockMvc
        .perform(MockMvcRequestBuilders.post(URL)
            .header("Authorization", "Bearer " + token)
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(request))
            .accept(MediaType.APPLICATION_JSON)).andReturn();

    assertEquals(HttpStatus.FORBIDDEN.value(), action.getResponse().getStatus());
  }

  @Test
  void charge_WrongCustomer_ThrowsForbidden() throws Exception {

    String token = jwtService.generateToken(unallowedCustomer.getEmail());

    ChargeRequest request = new ChargeRequest();
    request.setAmount(storedOrder.getPrice());
    request.setCurrency(Currency.gbp);
    request.setDescription("Valid charge");
    request.setStripeToken("tok_visa");
    request.setOrderId(storedOrder.getId());

    MvcResult action = mockMvc
        .perform(MockMvcRequestBuilders.post(URL)
            .header("Authorization", "Bearer " + token)
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(request))
            .accept(MediaType.APPLICATION_JSON)).andReturn();

    assertEquals(HttpStatus.FORBIDDEN.value(), action.getResponse().getStatus());
  }

  @Test
  void charge_CorrectCustomerValidCard_ReturnsResult() throws Exception {

    String token = jwtService.generateToken(storedCustomer.getEmail());

    ChargeRequest request = new ChargeRequest();
    request.setAmount(storedOrder.getPrice());
    request.setCurrency(Currency.gbp);
    request.setDescription("Valid charge");
    request.setStripeToken("tok_visa");
    request.setOrderId(storedOrder.getId());

    MvcResult action = mockMvc
        .perform(MockMvcRequestBuilders.post(URL)
            .header("Authorization", "Bearer " + token)
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(request))
            .accept(MediaType.APPLICATION_JSON)).andReturn();

    assertEquals(HttpStatus.OK.value(), action.getResponse().getStatus());

    Map<String,Object> response = objectMapper.readValue(
        action.getResponse().getContentAsString(), new TypeReference<>() {}
    );

    assertEquals("succeeded", response.get("status"));
    assertNotNull(response.get("id"));
    assertNotNull(response.get("chargeId"));
    assertNotNull(response.get("balanceTransaction"));
  }

  @Test
  void charge_CorrectCustomerDeclineCard_ReturnsErrorResult() throws Exception {

    String token = jwtService.generateToken(storedCustomer.getEmail());

    ChargeRequest request = new ChargeRequest();
    request.setAmount(storedOrder.getPrice());
    request.setCurrency(Currency.gbp);
    request.setDescription("Invalid charge");
    request.setStripeToken("tok_chargeDeclined");
    request.setOrderId(storedOrder.getId());

    MvcResult action = mockMvc
        .perform(MockMvcRequestBuilders.post(URL)
            .header("Authorization", "Bearer " + token)
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(request))
            .accept(MediaType.APPLICATION_JSON)).andReturn();

    assertEquals(HttpStatus.OK.value(), action.getResponse().getStatus());

    Map<String,Object> response = objectMapper.readValue(
        action.getResponse().getContentAsString(), new TypeReference<>() {}
    );

    assertTrue(response.containsKey("error"));
    assertNotNull(response.get("error"));
  }
}
