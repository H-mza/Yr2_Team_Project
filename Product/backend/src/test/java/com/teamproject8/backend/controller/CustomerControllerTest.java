package com.teamproject8.backend.controller;

import com.teamproject8.backend.dto.OrderDto;
import com.teamproject8.backend.factory.UserFactory;
import com.teamproject8.backend.filter.JwtAuthFilter;
import com.teamproject8.backend.models.Customer;
import com.teamproject8.backend.models.Order;
import com.teamproject8.backend.models.WaiterStaff;
import com.teamproject8.backend.models.enums.OrderStatus;
import com.teamproject8.backend.repository.MenuItemRepository;
import com.teamproject8.backend.repository.OrderMenuItemRepository;
import com.teamproject8.backend.repository.OrderRepository;
import com.teamproject8.backend.repository.UserInfoRepository;
import java.util.List;
import com.teamproject8.backend.service.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for CustomerController.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@AutoConfigureMockMvc()
public class CustomerControllerTest {

  @Autowired
  private MockMvc mockMvc;
  @Autowired
  private ObjectMapper objectMapper;

  @Autowired
  private JwtService jwtService;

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
  private List<Order> storedCustomerOrders;
  private Customer unallowedCustomer;
  private WaiterStaff storedWaiter;

  @BeforeEach
  void beforeEach() {
    orderRepository.deleteAll();
    menuItemRepository.deleteAll();
    omiRepository.deleteAll();
    userInfoRepository.deleteAll();

    storedCustomer = userFactory.customer(
        null,
        "Name",
        "name@example.com",
        "Password1234"
    );
    storedCustomer = userInfoRepository.save(storedCustomer);

    storedCustomerOrders = List.of(
        new Order(
            null,
            storedCustomer,
            null,
            1L,
            OrderStatus.ORDERED
        ),
        new Order(
            null,
            storedCustomer,
            null,
            2L,
            OrderStatus.ORDERED
        )
    );

    storedCustomer.setOrders(storedCustomerOrders);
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
  void getOrders_NonexistentUser_ReturnsNotFound() throws Exception {

    String token = jwtService.generateToken(storedWaiter.getEmail());

    MvcResult action = mockMvc
        .perform(MockMvcRequestBuilders.get("/api/customer/1234/orders") // ID doesn't exist
            .header("Authorization", "Bearer " + token)
            .contentType(MediaType.APPLICATION_JSON)
            .accept(MediaType.APPLICATION_JSON))
        .andReturn();

    assertEquals(HttpStatus.NOT_FOUND.value(), action.getResponse().getStatus());
  }

  @Test
  @WithMockUser(username = "staff@test.com", authorities = {"ROLE_WAITER"})
  void getOrders_ExistingUser_ReturnsOrders() throws Exception {

    String token = jwtService.generateToken(storedWaiter.getEmail());

    MvcResult action = mockMvc
        .perform(MockMvcRequestBuilders.get("/api/customer/" + storedCustomer.getId() + "/orders")
            .header("Authorization", "Bearer " + token)
            .contentType(MediaType.APPLICATION_JSON)
            .accept(MediaType.APPLICATION_JSON))
        .andReturn();

    assertEquals(HttpStatus.OK.value(), action.getResponse().getStatus());

    List<OrderDto> orders = objectMapper.readValue(
        action.getResponse().getContentAsString(), new TypeReference<>() {});

    assertEquals(storedCustomerOrders.size(), orders.size());
  }

  @Test
  void getOrders_DifferentCustomer_ReturnsForbidden() throws Exception {

    String token = jwtService.generateToken(unallowedCustomer.getEmail());

    MvcResult action = mockMvc
        .perform(MockMvcRequestBuilders.get("/api/customer/" + storedCustomer.getId() + "/orders")
            .header("Authorization", "Bearer " + token)
            .contentType(MediaType.APPLICATION_JSON)
            .accept(MediaType.APPLICATION_JSON))
        .andReturn();

    assertEquals(HttpStatus.FORBIDDEN.value(), action.getResponse().getStatus());
  }
}
