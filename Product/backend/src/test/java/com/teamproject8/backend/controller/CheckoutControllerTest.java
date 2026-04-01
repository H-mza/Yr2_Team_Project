package com.teamproject8.backend.controller;

import com.teamproject8.backend.factory.UserFactory;
import com.teamproject8.backend.models.Customer;
import com.teamproject8.backend.models.MenuItem;
import com.teamproject8.backend.models.Order;
import com.teamproject8.backend.models.WaiterStaff;
import com.teamproject8.backend.models.enums.OrderStatus;
import com.teamproject8.backend.repository.MenuItemRepository;
import com.teamproject8.backend.repository.OrderMenuItemRepository;
import com.teamproject8.backend.repository.OrderRepository;
import com.teamproject8.backend.repository.UserInfoRepository;
import com.teamproject8.backend.service.JwtService;
import com.teamproject8.backend.service.OrderService;
import org.junit.jupiter.api.AfterEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.transaction.annotation.Transactional;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for CheckoutController.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@AutoConfigureMockMvc()
@Transactional
@ActiveProfiles("test")
public class CheckoutControllerTest {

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

  private final String URL = "/api/checkout";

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
  void checkout_NonexistentOrder_ThrowsNotFound() throws Exception {

    String token = jwtService.generateToken(storedCustomer.getEmail());

    MvcResult action = mockMvc
        .perform(MockMvcRequestBuilders.get(URL + "/1234") // ID doesn't exist
            .header("Authorization", "Bearer " + token))
        .andReturn();

    assertEquals(HttpStatus.NOT_FOUND.value(), action.getResponse().getStatus());
  }

  @Test
  void checkout_CancelledOrder_ThrowsNotFound() throws Exception {

    String token = jwtService.generateToken(storedCustomer.getEmail());

    MvcResult action = mockMvc
        .perform(MockMvcRequestBuilders.get(URL + "/" + storedCancelledOrder.getId())
            .header("Authorization", "Bearer " + token))
        .andReturn();

    assertEquals(HttpStatus.NOT_FOUND.value(), action.getResponse().getStatus());
  }

  @Test
  void checkout_PaidForOrder_ThrowsNotFound() throws Exception {

    String token = jwtService.generateToken(storedCustomer.getEmail());

    MvcResult action = mockMvc
        .perform(MockMvcRequestBuilders.get(URL + "/" + storedPaidForOrder.getId())
            .header("Authorization", "Bearer " + token))
        .andReturn();

    assertEquals(HttpStatus.NOT_FOUND.value(), action.getResponse().getStatus());
  }

  @Test
  void checkout_NotCustomer_ThrowsForbidden() throws Exception {

    String token = jwtService.generateToken(storedWaiter.getEmail());

    MvcResult action = mockMvc
        .perform(MockMvcRequestBuilders.get(URL + "/" + storedOrder.getId())
            .header("Authorization", "Bearer " + token))
        .andReturn();

    assertEquals(HttpStatus.FORBIDDEN.value(), action.getResponse().getStatus());
  }

  @Test
  void checkout_WrongCustomer_ThrowsForbidden() throws Exception {

    String token = jwtService.generateToken(unallowedCustomer.getEmail());

    MvcResult action = mockMvc
        .perform(MockMvcRequestBuilders.get(URL + "/" + storedOrder.getId())
            .header("Authorization", "Bearer " + token))
        .andReturn();

    assertEquals(HttpStatus.FORBIDDEN.value(), action.getResponse().getStatus());
  }

  @Test
  void checkout_CorrectCustomer_ReturnsString() throws Exception {

    String token = jwtService.generateToken(storedCustomer.getEmail());

    MvcResult action = mockMvc
        .perform(MockMvcRequestBuilders.get(URL + "/" + storedOrder.getId())
            .header("Authorization", "Bearer " + token))
        .andReturn();

    assertEquals(HttpStatus.OK.value(), action.getResponse().getStatus());

    String response = action.getResponse().getContentAsString();
    assertEquals("checkout", response);
  }
}
