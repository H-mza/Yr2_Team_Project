package com.teamproject8.backend.controller;

import com.teamproject8.backend.dto.OrderDto;
import com.teamproject8.backend.dto.OrderMenuItemDto;
import com.teamproject8.backend.factory.UserFactory;
import com.teamproject8.backend.models.Customer;
import com.teamproject8.backend.models.MenuItem;
import com.teamproject8.backend.models.Order;
import com.teamproject8.backend.models.OrderMenuItem;
import com.teamproject8.backend.models.UserInfo;
import com.teamproject8.backend.models.WaiterStaff;
import com.teamproject8.backend.models.enums.OrderStatus;
import com.teamproject8.backend.repository.MenuItemRepository;
import com.teamproject8.backend.repository.OrderMenuItemRepository;
import com.teamproject8.backend.repository.OrderRepository;
import com.teamproject8.backend.repository.UserInfoRepository;
import com.teamproject8.backend.service.JwtService;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests for OrderController.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@AutoConfigureMockMvc()
@Transactional
@ActiveProfiles("test")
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
  private UserInfoRepository userRepository;

  @Autowired
  private JwtService jwtService;
  @Autowired
  private OrderService orderService;
  @Autowired
  private UserFactory userFactory;

  private List<Order> storedOrders;
  private List<MenuItem> storedMenuItems;
  private List<OrderMenuItem> storedOmis;
  private List<UserInfo> storedUsers;

  @BeforeEach
  void beforeEach() {
    storedOrders = new ArrayList<>();
    storedMenuItems = new ArrayList<>();
    storedOmis = new ArrayList<>();
    storedUsers = new ArrayList<>();

    MenuItem menuItem1 = new MenuItem();
    menuItem1.setName("Burger");
    menuItem1.setDescription("It's a burger.");
    menuItem1.setPrice(735L);
    menuItem1.setCalories(1231L);
    menuItem1.setStock(3L);
    menuItem1.setDietaryRestrictions(new ArrayList<>());
    menuItem1 = menuItemRepository.save(menuItem1);
    storedMenuItems.add(menuItem1);

    MenuItem menuItem2 = new MenuItem();
    menuItem2.setName("Chips");
    menuItem2.setDescription("Chips.");
    menuItem2.setPrice(300L);
    menuItem2.setCalories(100L);
    menuItem2.setStock(6L);
    menuItem2.setDietaryRestrictions(new ArrayList<>());
    menuItem2 = menuItemRepository.save(menuItem2);
    storedMenuItems.add(menuItem2);

    MenuItem menuItem3 = new MenuItem();
    menuItem3.setName("Steak");
    menuItem3.setDescription("It's a steak.");
    menuItem3.setPrice(1599L);
    menuItem3.setCalories(800L);
    menuItem3.setStock(25L);
    menuItem3.setDietaryRestrictions(new ArrayList<>());
    menuItem3 = menuItemRepository.save(menuItem3);
    storedMenuItems.add(menuItem3);

    Customer customer1 = userFactory.customer();
    customer1.setName("Customer One");
    customer1.setEmail("FakeEmail@place.com");
    customer1.setPassword("Password123");
    customer1 = userRepository.save(customer1);
    storedUsers.add(customer1);

    Customer customer2 = userFactory.customer();
    customer2.setName("Customer Two");
    customer2.setEmail("FakeEmail2@place.com");
    customer2.setPassword("Password123");
    customer2 = userRepository.save(customer2);
    storedUsers.add(customer2);

    Customer customer3 = userFactory.customer();
    customer3.setName("Customer Three");
    customer3.setEmail("FakeEmail3@place.com");
    customer3.setPassword("Password123");
    customer3 = userRepository.save(customer3);
    storedUsers.add(customer3);

    WaiterStaff waiter = userFactory.waiter();
    waiter.setName("Waiter One");
    waiter.setEmail("FakeEmail4@place.com");
    waiter.setPassword("Password123");
    waiter = userRepository.save(waiter);
    storedUsers.add(waiter);

    Order order1 = new Order();
    order1.setTableNumber(1L);
    order1.setStatus(OrderStatus.ORDERED);
    order1.setCustomer(customer1);
    order1 = orderRepository.save(order1);
    order1 = orderService.setItem(order1.getId(), menuItem1.getId(), 1L);
    storedOrders.add(order1);

    Order order2 = new Order();
    order2.setTableNumber(2L);
    order2.setStatus(OrderStatus.ORDERED);
    order2.setCustomer(customer2);
    order2 = orderRepository.save(order2);
    order2 = orderService.setItem(order2.getId(), menuItem1.getId(), 2L);
    storedOrders.add(order2);

    Order order3 = new Order();
    order3.setTableNumber(3L);
    order3.setStatus(OrderStatus.ORDERED);
    order3.setCustomer(customer3);
    order3 = orderRepository.save(order3);
    order3 = orderService.setItem(order3.getId(), menuItem1.getId(), 1L);
    order3 = orderService.setItem(order3.getId(), menuItem3.getId(), 1L);
    storedOrders.add(order3);
  }

  @Test
  void addOrderTest() throws Exception {

    String token = jwtService.generateToken(storedUsers.get(0).getEmail());

    LocalDateTime early = LocalDateTime.now();
    Long tableNumber = 1L;
    OrderStatus status = OrderStatus.ORDERED;

    Order order = new Order();
    order.setTableNumber(tableNumber);
    order.setStatus(status);

    MvcResult action = mockMvc
        .perform(MockMvcRequestBuilders.post("/order").contentType(MediaType.APPLICATION_JSON)
            .header("Authorization", "Bearer " + token)
            .content(objectMapper.writeValueAsString(order))
            .accept(MediaType.APPLICATION_JSON))
        .andReturn();

    assertEquals(HttpStatus.OK.value(), action.getResponse().getStatus());

    OrderDto orderDto = objectMapper.readValue(
        action.getResponse().getContentAsString(), OrderDto.class);

    assertTrue(early.isBefore(orderDto.creationTime()));
    assertEquals(tableNumber, orderDto.tableNumber());
    assertEquals(status, orderDto.status());
  }

  @Test
  void getOrdersTest() throws Exception {

    String token = jwtService.generateToken(storedUsers.get(0).getEmail());

    Map<String, String> params = new HashMap<>();

    MvcResult action = mockMvc
        .perform(MockMvcRequestBuilders.get("/order").contentType(MediaType.APPLICATION_JSON)
            .header("Authorization", "Bearer " + token)
            .content(objectMapper.writeValueAsString(params))
            .accept(MediaType.APPLICATION_JSON))
        .andReturn();

    List<OrderDto> orders = objectMapper.readValue(
        action.getResponse().getContentAsString(), new TypeReference<>() {
        });

    assertEquals(storedOrders.size(), orders.size());
    for (int i = 0; i < orders.size(); i++) {
      assertEquals(storedOrders.get(i).getId(), orders.get(i).id());
      assertEquals(storedOrders.get(i).getCreationTime(), orders.get(i).creationTime());
      assertEquals(storedOrders.get(i).getTableNumber(), orders.get(i).tableNumber());
      assertEquals(storedOrders.get(i).getStatus(), orders.get(i).status());
      assertEquals(storedOrders.get(i).getWaiter(), orders.get(i).waiter());
    }
  }

  @Test
  void updateStatusTest() throws Exception {

    String token = jwtService.generateToken(storedUsers.get(0).getEmail());

    OrderStatus newStatus = OrderStatus.PREPARING;
    Order existingOrder = storedOrders.getFirst();
    existingOrder.setStatus(newStatus);

    Map<String, String> body = Map.of("status", newStatus.name());

    MvcResult action = mockMvc.perform(MockMvcRequestBuilders
            .patch("/order/" + existingOrder.getId() + "/status")
            .header("Authorization", "Bearer " + token)
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(body))
            .accept(MediaType.APPLICATION_JSON))
        .andReturn();

    assertEquals(HttpStatus.OK.value(), action.getResponse().getStatus());

    OrderDto orderDto = objectMapper.readValue(
        action.getResponse().getContentAsString(), OrderDto.class);

    assertEquals(existingOrder.getId(), orderDto.id());
    assertEquals(existingOrder.getCreationTime(), orderDto.creationTime());
    assertEquals(existingOrder.getTableNumber(), orderDto.tableNumber());
    assertEquals(newStatus, orderDto.status());
  }

  @Test
  void updateExistingItemQuantityTest() throws Exception {

    String token = jwtService.generateToken(storedUsers.get(0).getEmail());

    Order existingOrder = storedOrders.get(1);
    MenuItem burger = storedMenuItems.get(0);

    Map<String, Long> body = Map.of("itemId", burger.getId(), "quantity", 5L);

    MvcResult action =
        mockMvc
            .perform(MockMvcRequestBuilders.post("/order/" + existingOrder.getId() + "/item")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(body))
                .accept(MediaType.APPLICATION_JSON))
            .andReturn();

    assertEquals(HttpStatus.OK.value(), action.getResponse().getStatus());

    OrderDto orderDto = objectMapper.readValue(
        action.getResponse().getContentAsString(), OrderDto.class);

    OrderMenuItemDto omi = orderDto.items()
        .stream()
        .filter(o -> o.menuItem().id().equals(burger.getId()))
        .findFirst()
        .orElseThrow();

    assertEquals(5L, omi.quanity());
  }

  @Test
  void deleteExistingItemWhenQuantityZeroTest() throws Exception {

    String token = jwtService.generateToken(storedUsers.get(0).getEmail());

    Order existingOrder = storedOrders.get(2);
    MenuItem burger = storedMenuItems.get(0);

    Map<String, Long> body = Map.of("itemId", burger.getId(), "quantity", 0L);

    MvcResult action =
        mockMvc
            .perform(MockMvcRequestBuilders.post("/order/" + existingOrder.getId() + "/item")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(body))
                .accept(MediaType.APPLICATION_JSON))
            .andReturn();

    assertEquals(HttpStatus.OK.value(), action.getResponse().getStatus());

    OrderDto orderDto = objectMapper.readValue(
        action.getResponse().getContentAsString(), OrderDto.class);

    boolean burgerStillPresent = orderDto.items().stream()
        .anyMatch(o -> o.menuItem().id().equals(burger.getId()));

    assertFalse(burgerStillPresent);
  }

  @Test
  void addNewItemAndSetQuantityTest() throws Exception {

    String token = jwtService.generateToken(storedUsers.get(0).getEmail());

    Order existingOrder = storedOrders.get(0); // order1
    MenuItem chips = storedMenuItems.get(1); // menuItem2

    Map<String, Long> body = Map.of("itemId", chips.getId(), "quantity", 4L);

    MvcResult action =
        mockMvc
            .perform(MockMvcRequestBuilders.post("/order/" + existingOrder.getId() + "/item")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(body))
                .accept(MediaType.APPLICATION_JSON))
            .andReturn();

    assertEquals(HttpStatus.OK.value(), action.getResponse().getStatus());

    OrderDto orderDto = objectMapper.readValue(
        action.getResponse().getContentAsString(), OrderDto.class);

    OrderMenuItemDto omi = orderDto.items().stream()
        .filter(o -> o.menuItem().id().equals(chips.getId())).findFirst().orElseThrow();

    assertEquals(4L, omi.quanity());
  }

  @Test
  void assignWaiterTest() throws Exception {
    WaiterStaff waiter = (WaiterStaff) storedUsers.get(3);
    String token = jwtService.generateToken(waiter.getEmail());

    Order existingOrder = storedOrders.getFirst();

    MvcResult action = mockMvc.perform(MockMvcRequestBuilders
            .patch("/order/" + existingOrder.getId() + "/waiter/" + waiter.getId())
            .header("Authorization", "Bearer " + token)
            .accept(MediaType.APPLICATION_JSON))
        .andReturn();

    assertEquals(HttpStatus.OK.value(), action.getResponse().getStatus());

    OrderDto orderDto = objectMapper.readValue(
        action.getResponse().getContentAsString(), OrderDto.class);

    assertEquals(existingOrder.getId(), orderDto.id());
    assertEquals(waiter.getId(), orderDto.waiter().getId());
  }

  @Test
  void assignWaiterNotFoundTest() throws Exception {
    WaiterStaff waiter = (WaiterStaff) storedUsers.get(3);
    String token = jwtService.generateToken(waiter.getEmail());

    Order existingOrder = storedOrders.getFirst();

    MvcResult action = mockMvc.perform(MockMvcRequestBuilders
            .patch("/order/" + existingOrder.getId() + "/waiter/99999")
            .header("Authorization", "Bearer " + token)
            .accept(MediaType.APPLICATION_JSON))
        .andReturn();

    assertEquals(HttpStatus.NOT_FOUND.value(), action.getResponse().getStatus());
  }

  @Test
  void updateNoteTest() throws Exception {
    WaiterStaff waiter = (WaiterStaff) storedUsers.get(3);
    String token = jwtService.generateToken(waiter.getEmail());

    Order existingOrder = storedOrders.getFirst();

    String newNote = "141rfwa";
    Map<String, String> request = new HashMap<>();
    request.put("note", newNote);

    MvcResult action = mockMvc.perform(MockMvcRequestBuilders
            .patch("/order/" + existingOrder.getId() + "/note")
            .header("Authorization", "Bearer " + token)
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(request))
            .accept(MediaType.APPLICATION_JSON))
        .andReturn();

    assertEquals(HttpStatus.OK.value(), action.getResponse().getStatus());

    OrderDto orderDto = objectMapper.readValue(
        action.getResponse().getContentAsString(), OrderDto.class);
    assertEquals(newNote, orderDto.note());
  }
}
