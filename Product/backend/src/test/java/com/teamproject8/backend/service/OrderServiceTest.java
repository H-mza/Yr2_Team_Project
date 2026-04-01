package com.teamproject8.backend.service;

import com.teamproject8.backend.dto.SseDto;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.teamproject8.backend.factory.UserFactory;
import com.teamproject8.backend.mapper.OrderMapper;
import com.teamproject8.backend.models.AdminStaff;
import com.teamproject8.backend.models.Customer;
import com.teamproject8.backend.models.KitchenStaff;
import com.teamproject8.backend.models.MenuItem;
import com.teamproject8.backend.models.OrderMenuItem;
import com.teamproject8.backend.models.WaiterStaff;
import com.teamproject8.backend.repository.AllergenRepository;
import com.teamproject8.backend.repository.DietaryRestrictionRepository;
import com.teamproject8.backend.repository.MenuCategoryRepository;
import com.teamproject8.backend.repository.MenuItemRepository;
import com.teamproject8.backend.repository.UserInfoRepository;
import com.teamproject8.backend.sse.SseChannel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import com.teamproject8.backend.models.Order;
import com.teamproject8.backend.models.enums.OrderStatus;
import com.teamproject8.backend.repository.OrderRepository;
import com.teamproject8.backend.repository.WaiterStaffRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.data.rest.webmvc.ResourceNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.annotation.Transactional;
import java.util.ArrayList;
import java.util.List;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@ActiveProfiles("test")
public class OrderServiceTest {

  @Autowired
  private OrderRepository orderRepository;
  @Autowired
  private WaiterStaffRepository waiterStaffRepository;
  @Autowired
  private OrderMapper orderMapper;
  @MockitoBean
  private NotificationService notificationService;

  @Mock
  private SseChannel<Customer> customerChannel;
  @Mock
  private SseChannel<WaiterStaff> waiterChannel;
  @Mock
  private SseChannel<KitchenStaff> kitchenChannel;
  @Mock
  private SseChannel<AdminStaff> adminChannel;

  private final UserFactory userFactory = new UserFactory();

  @Autowired
  private OrderService orderService;

  @Autowired
  private UserInfoRepository userInfoRepository;
  @Autowired
  private PasswordEncoder passwordEncoder;
  @Autowired
  private UserInfoService userInfoService;

  @Autowired
  private MenuItemRepository menuItemRepository;
  @Autowired
  private DietaryRestrictionRepository dietaryRestrictionRepository;
  @Autowired
  private MenuCategoryRepository menuCategoryRepository;
  @Autowired
  private AllergenRepository allergenRepository;
  @Autowired
  private FileService fileService;
  @Autowired
  private MenuItemService menuItemService;

  private Order order;

  @BeforeEach
  void setup() {
    MockitoAnnotations.openMocks(this);

    order = new Order();
    order.setTableNumber(5L);
    order.setStatus(OrderStatus.PREPARING); // initial state doesn't matter
    order.setCustomer(userInfoRepository.save(userFactory.customer(
        null,
        "Name",
        "email@example.com",
        "Password123"
    )));
    order = orderRepository.save(order);

    when(notificationService.getCustomerChannel()).thenReturn(customerChannel);
    when(notificationService.getWaiterChannel()).thenReturn(waiterChannel);
    when(notificationService.getKitchenChannel()).thenReturn(kitchenChannel);
    when(notificationService.getAdminChannel()).thenReturn(adminChannel);
  }

  @Test
  void notifiesOnOrdered() {
    // notification triggered when status becomes ORDERED

    orderService.updateOrderStatus(order, OrderStatus.ORDERED);

    verify(customerChannel).notify(any(), any());
    verify(waiterChannel).notifyAll(any());
    verify(kitchenChannel).notifyAll(any());
  }

  @Test
  void sendsCorrectData() {
    // notification contains correct order data
    orderService.updateOrderStatus(order, OrderStatus.ORDERED);

    verify(customerChannel).notify(eq(order.getCustomer()), argThat(
        event -> {
          if (!(event instanceof SseDto response)) {
            return false;
          }
          return response.orderDto().id().equals(order.getId()) &&
              response.orderDto().tableNumber().equals(order.getTableNumber());
        }
    ));
  }

  @Test
  void assignWaiterSuccess() {
    WaiterStaff waiter = userFactory.waiter(null, "Waiter", "waiter@test.com", "Password123", true);
    waiter = waiterStaffRepository.save(waiter);

    Order order = new Order();
    order.setTableNumber(123L);
    order.setStatus(OrderStatus.ORDERED);
    order = orderService.add(order);

    Order result = orderService.assignWaiter(order.getId(), waiter.getId());

    assertEquals(waiter.getId(), result.getWaiter().getId());
    assertEquals(order.getId(), result.getId());
  }

  @Test
  void assignWaiterOrderNotFound() {

    WaiterStaff waiter = waiterStaffRepository.save(
        userFactory.waiter(null, "Waiter", "waiter@test.com", "Password123", true));

    assertThrows(ResourceNotFoundException.class,
        () -> orderService.assignWaiter(999L, waiter.getId()));
  }

  @Test
  void assignWaiterWaiterNotFound() {

    Order order = new Order();
    order.setTableNumber(123L);
    order.setStatus(OrderStatus.ORDERED);
    Order orderFinal = orderService.add(order);

    assertThrows(ResourceNotFoundException.class,
        () -> orderService.assignWaiter(orderFinal.getId(), 999L));
  }

  @Test
  void testAdd() {
    Order order = new Order();
    order.setTableNumber(123L);
    order.setStatus(OrderStatus.ORDERED);

    Order added = orderService.add(order);

    assertEquals(order.getTableNumber(), added.getTableNumber());
    assertEquals(order.getStatus(), added.getStatus());
    assertNotNull(order.getCreationTime());
    assertNotNull(order.getOrderMenuItems());
  }

  @Test
  void testAddOrderCustomer() {
    Order order = new Order();
    order.setTableNumber(123L);
    order.setStatus(OrderStatus.ORDERED);

    Customer customer = new Customer();
    customer.setName("Name");
    customer.setEmail("email@example2.com");
    customer.setPassword("Password123");
    customer = userInfoService.addUser(customer);

    Order added = orderService.add(order, customer);

    assertEquals(order.getTableNumber(), added.getTableNumber());
    assertEquals(order.getStatus(), added.getStatus());
    assertNotNull(order.getCreationTime());
    assertNotNull(order.getOrderMenuItems());
    assertEquals(customer.getId(), order.getCustomer().getId());
  }

  @Test
  void testGetAll() {
    orderRepository.deleteAll();

    List<Order> orders = insertOrders();
    List<Order> getAll = orderService.getAll();

    assertEquals(orders.size(), getAll.size());

    for (int i = 0; i < getAll.size(); i++) {
      assertEquals(orders.get(i).getTableNumber(), getAll.get(i).getTableNumber());
      assertEquals(orders.get(i).getStatus(), getAll.get(i).getStatus());
    }
  }

  @Test
  void testGet() {
    Order testOrder = insertOrders().getFirst();
    Order getOrder = orderService.get(testOrder.getId());

    assertEquals(testOrder.getTableNumber(), getOrder.getTableNumber());
    assertEquals(testOrder.getStatus(), getOrder.getStatus());
  }

  @Test
  void testUpdateOrderStatusIdStatus() {
    Order testOrder = insertOrders().getFirst();
    Order updatedOrder = orderService.updateOrderStatus(testOrder.getId(), "READY");

    assertEquals(testOrder.getTableNumber(), updatedOrder.getTableNumber());
    assertEquals(OrderStatus.READY, updatedOrder.getStatus());
  }

  @Test
  void testUpdateOrderStatus() {
    Order testOrder = insertOrders().getFirst();
    Order updatedOrder = orderService.updateOrderStatus(testOrder, OrderStatus.READY);

    assertEquals(testOrder.getTableNumber(), updatedOrder.getTableNumber());
    assertEquals(OrderStatus.READY, updatedOrder.getStatus());
  }

  @Test
  void testSetItem() {
    MenuItem menuItem = new MenuItem();
    menuItem.setName("My Menu Item");
    menuItem.setDescription("Desc");
    menuItem.setPrice(10000L);
    menuItem.setCostToCreate(100L);
    menuItem.setStock(10L);
    menuItem.setCalories(2525L);
    menuItem = menuItemService.add(menuItem);

    Long quantity = 100L;

    Order testOrder = insertOrders().getFirst();
    Order updatedOrder = orderService.setItem(
        testOrder.getId(),
        menuItem.getId(),
        quantity
    );

    assertNotNull(updatedOrder.getOrderMenuItems());
    assertEquals(1, updatedOrder.getOrderMenuItems().size());

    OrderMenuItem orderMenuItem = updatedOrder.getOrderMenuItems().getFirst();
    assertEquals(quantity, orderMenuItem.getQuantity());
    assertEquals(menuItem.getId(), orderMenuItem.getMenuItem().getId());
  }

  @Test
  void testSetItemZero() {
    MenuItem menuItem = new MenuItem();
    menuItem.setName("My Menu Item");
    menuItem.setDescription("Desc");
    menuItem.setPrice(10000L);
    menuItem.setCostToCreate(100L);
    menuItem.setStock(10L);
    menuItem.setCalories(2525L);
    menuItem = menuItemService.add(menuItem);

    Order testOrder = insertOrders().getFirst();
    testOrder = orderService.setItem(
        testOrder.getId(),
        menuItem.getId(),
        100L
    );

    Order updatedOrder = orderService.setItem(
        testOrder.getId(),
        menuItem.getId(),
        0L
    );

    assertNotNull(updatedOrder.getOrderMenuItems());
    assertEquals(0, updatedOrder.getOrderMenuItems().size());
  }

  @Test
  void testUpdateNote() {
    Order testOrder = insertOrders().getFirst();

    String newNote = "145134134q3tegeg";
    Order updatedOrder = orderService.updateNote(testOrder.getId(), newNote);

    assertEquals(newNote, updatedOrder.getNote());
  }

  private List<Order> insertOrders() {
    List<Order> orders = new ArrayList<>();
    for (int i = 0; i < 10; i++) {
      Order order = new Order();
      order.setTableNumber((long) i);
      order.setStatus(OrderStatus.ORDERED);
      order = orderRepository.save(order);
      orders.add(order);
    }
    return orders;
  }
}
