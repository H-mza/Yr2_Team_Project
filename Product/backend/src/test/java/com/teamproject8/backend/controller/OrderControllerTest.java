package com.teamproject8.backend.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.teamproject8.backend.models.Customer;
import com.teamproject8.backend.models.MenuItem;
import com.teamproject8.backend.models.Order;
import com.teamproject8.backend.models.OrderMenuItem;
import com.teamproject8.backend.models.enums.OrderStatus;
import com.teamproject8.backend.repository.MenuItemRepository;
import com.teamproject8.backend.repository.OrderMenuItemRepository;
import com.teamproject8.backend.repository.OrderRepository;
import com.teamproject8.backend.repository.UserRepository;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;


/**
 * Unit tests for OrderController.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@AutoConfigureMockMvc
public class OrderControllerTest {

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
  private UserRepository customerRepository;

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

    storedOrders = new ArrayList<>();
    storedMenuItems = new ArrayList<>();
    storedOmis = new ArrayList<>();
    storedCustomers = new ArrayList<>();

    MenuItem menuItem1 = new MenuItem();
    menuItem1.setName("Burger");
    menuItem1.setDescription("It's a burger.");
    menuItem1.setPrice(7.35);
    menuItem1.setCalories(1231L);
    menuItem1.setStock(3L);
    menuItem1.setDietaryRestrictions(new ArrayList<>());
    menuItem1 = menuItemRepository.save(menuItem1);
    storedMenuItems.add(menuItem1);

    MenuItem menuItem2 = new MenuItem();
    menuItem2.setName("Chips");
    menuItem2.setDescription("Chips.");
    menuItem2.setPrice(3.00);
    menuItem2.setCalories(100L);
    menuItem2.setStock(6L);
    menuItem2.setDietaryRestrictions(new ArrayList<>());
    menuItem2 = menuItemRepository.save(menuItem2);
    storedMenuItems.add(menuItem2);

    MenuItem menuItem3 = new MenuItem();
    menuItem3.setName("Steak");
    menuItem3.setDescription("It's a steak.");
    menuItem3.setPrice(15.99);
    menuItem3.setCalories(800L);
    menuItem3.setStock(25L);
    menuItem3.setDietaryRestrictions(new ArrayList<>());
    menuItem3 = menuItemRepository.save(menuItem3);
    storedMenuItems.add(menuItem3);

    Customer customer1 = new Customer();
    customer1 = customerRepository.save(customer1);
    storedCustomers.add(customer1);

    Customer customer2 = new Customer();
    customer2 = customerRepository.save(customer2);
    storedCustomers.add(customer2);

    Customer customer3 = new Customer();
    customer3 = customerRepository.save(customer3);
    storedCustomers.add(customer3);

    Order order1 = new Order();
    order1.setTableNumber(1L);
    order1.addItem(menuItem1);
    order1.setStatus(OrderStatus.ORDERED);
    order1.setCustomer(customer1);
    order1 = orderRepository.save(order1);
    storedOrders.add(order1);

    Order order2 = new Order();
    order2.setTableNumber(2L);
    order2.addItem(menuItem1);
    order2.addItem(menuItem1);
    order2.setStatus(OrderStatus.ORDERED);
    order1.setCustomer(customer2);
    order2 = orderRepository.save(order2);
    storedOrders.add(order2);

    Order order3 = new Order();
    order3.setTableNumber(3L);
    order3.addItem(menuItem1);
    order3.addItem(menuItem3);
    order3.setStatus(OrderStatus.ORDERED);
    order1.setCustomer(customer3);
    order3 = orderRepository.save(order3);
    storedOrders.add(order3);

  }



}
