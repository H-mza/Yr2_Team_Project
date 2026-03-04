package com.teamproject8.backend.controller;

import com.teamproject8.backend.dto.OrderDto;
import com.teamproject8.backend.dto.OrderMenuItemDto;
import com.teamproject8.backend.models.Customer;
import com.teamproject8.backend.models.MenuItem;
import com.teamproject8.backend.models.Order;
import com.teamproject8.backend.models.OrderMenuItem;
import com.teamproject8.backend.models.enums.OrderStatus;
import com.teamproject8.backend.repository.MenuItemRepository;
import com.teamproject8.backend.repository.OrderMenuItemRepository;
import com.teamproject8.backend.repository.OrderRepository;
import com.teamproject8.backend.repository.UserInfoRepository;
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
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for CustomerController.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@AutoConfigureMockMvc(addFilters = false)
public class CustomerControllerTest {

  @Autowired
  private MockMvc mockMvc;
  @Autowired
  private ObjectMapper objectMapper;

  @Autowired
  private OrderRepository orderRepository;
  @Autowired
  private MenuItemRepository menuItemRepository;
  @Autowired
  private OrderMenuItemRepository omiRepository;
  @Autowired
  private UserInfoRepository customerRepository;

  private Customer storedCustomer;
  private List<Order> storedCustomerOrders;

  @BeforeEach
  void beforeEach() {
    orderRepository.deleteAll();
    menuItemRepository.deleteAll();
    omiRepository.deleteAll();
    customerRepository.deleteAll();

    storedCustomer = new Customer(
        null,
        "Name",
        "name@example.com",
        "1234",
        null
    );
    storedCustomer = customerRepository.save(storedCustomer);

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
    storedCustomer = customerRepository.save(storedCustomer);
  }

  @Test
  void getOrders_NonexistentUser_Returns404() throws Exception {

    MvcResult action = mockMvc
        .perform(MockMvcRequestBuilders.get("/customer/1234/orders") // ID doesn't exist
            .contentType(MediaType.APPLICATION_JSON)
            .accept(MediaType.APPLICATION_JSON))
        .andReturn();

    assertEquals(HttpStatus.NOT_FOUND.value(), action.getResponse().getStatus());
  }

  @Test
  void getOrders_ExistingUser_ReturnsOrders() throws Exception {

    MvcResult action = mockMvc
        .perform(MockMvcRequestBuilders.get("/customer/" + storedCustomer.getId() + "/orders")
            .contentType(MediaType.APPLICATION_JSON)
            .accept(MediaType.APPLICATION_JSON))
        .andReturn();

    assertEquals(HttpStatus.OK.value(), action.getResponse().getStatus());

    List<OrderDto> orders = objectMapper.readValue(
        action.getResponse().getContentAsString(), new TypeReference<>() {});

    assertEquals(storedCustomerOrders.size(), orders.size());
  }
}
