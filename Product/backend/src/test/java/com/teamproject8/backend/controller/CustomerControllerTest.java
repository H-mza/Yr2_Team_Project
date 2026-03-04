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

  private List<Order> storedOrders;
  private List<MenuItem> storedMenuItems;
  private List<OrderMenuItem> storedOmis;
  private List<Customer> storedCustomers;

  @BeforeEach
  void beforeEach() {
    orderRepository.deleteAll();
    menuItemRepository.deleteAll();
    omiRepository.deleteAll();
    customerRepository.deleteAll();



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
}
