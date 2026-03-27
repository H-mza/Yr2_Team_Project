package com.teamproject8.backend.service;

import com.teamproject8.backend.factory.UserFactory;
import com.teamproject8.backend.models.Customer;
import com.teamproject8.backend.models.MenuItem;
import com.teamproject8.backend.models.Order;
import com.teamproject8.backend.models.OrderMenuItem;
import com.teamproject8.backend.models.enums.OrderStatus;
import com.teamproject8.backend.repository.MenuItemRepository;
import com.teamproject8.backend.repository.OrderMenuItemRepository;
import com.teamproject8.backend.repository.OrderRepository;
import com.teamproject8.backend.repository.UserInfoRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@ActiveProfiles("test")
public class OrderMenuItemServiceTest {

  @Autowired
  private OrderMenuItemService orderMenuItemService;
  @Autowired
  private OrderMenuItemRepository orderMenuItemRepository;
  @Autowired
  private OrderRepository orderRepository;
  @Autowired
  private UserInfoRepository userInfoRepository;
  @Autowired
  private MenuItemRepository menuItemRepository;
  @Autowired
  private UserFactory userFactory;

  @Test
  void testAdd() {
    OrderMenuItem orderMenuItem = createOrderMenuItem();

    OrderMenuItem added = orderMenuItemService.add(orderMenuItem);

    assertEquals(orderMenuItem.getQuantity(), added.getQuantity());
    assertEquals(orderMenuItem.getMenuItem().getId(), added.getMenuItem().getId());
    assertEquals(orderMenuItem.getOrder().getId(), added.getOrder().getId());
  }

  @Test
  void testGet() {
    OrderMenuItem orderMenuItem = createOrderMenuItem();
    orderMenuItem = orderMenuItemRepository.save(orderMenuItem);

    OrderMenuItem get = orderMenuItemService.get(orderMenuItem.getId());

    assertEquals(orderMenuItem.getQuantity(), get.getQuantity());
    assertEquals(orderMenuItem.getMenuItem().getId(), get.getMenuItem().getId());
    assertEquals(orderMenuItem.getOrder().getId(), get.getOrder().getId());
  }

  @Test
  void testGetOrderIdMenuItemId() {
    OrderMenuItem orderMenuItem = createOrderMenuItem();
    orderMenuItem = orderMenuItemRepository.save(orderMenuItem);

    OrderMenuItem get = orderMenuItemService.get(
        orderMenuItem.getOrder().getId(),
        orderMenuItem.getMenuItem().getId()
    );

    assertEquals(orderMenuItem.getQuantity(), get.getQuantity());
    assertEquals(orderMenuItem.getMenuItem().getId(), get.getMenuItem().getId());
    assertEquals(orderMenuItem.getOrder().getId(), get.getOrder().getId());
  }

  @Test
  void testUpdate() {
    OrderMenuItem orderMenuItem = createOrderMenuItem();
    orderMenuItem = orderMenuItemRepository.save(orderMenuItem);

    OrderMenuItem toUpdate = new OrderMenuItem();
    toUpdate.setOrder(orderMenuItem.getOrder());
    toUpdate.setMenuItem(orderMenuItem.getMenuItem());
    toUpdate.setQuantity(123131L);
    toUpdate.setCustomisation("144134124141");

    OrderMenuItem updated = orderMenuItemService.update(
        orderMenuItem.getId(),
        toUpdate
    );

    assertEquals(orderMenuItem.getId(), updated.getId());
    assertEquals(toUpdate.getQuantity(), updated.getQuantity());
    assertEquals(toUpdate.getMenuItem().getId(), updated.getMenuItem().getId());
    assertEquals(toUpdate.getOrder().getId(), updated.getOrder().getId());
    assertEquals(toUpdate.getCustomisation(), updated.getCustomisation());
  }

  @Test
  void testDelete() {
    OrderMenuItem orderMenuItem = createOrderMenuItem();
    orderMenuItem = orderMenuItemRepository.save(orderMenuItem);

    orderMenuItemService.delete(orderMenuItem);

    assertTrue(orderMenuItemRepository.findById(orderMenuItem.getId()).isEmpty());
  }

  @Test
  void testUpdateCustomisation() {
    OrderMenuItem orderMenuItem = createOrderMenuItem();
    orderMenuItem = orderMenuItemRepository.save(orderMenuItem);

    String customisation = "1452352523523";

    OrderMenuItem updated = orderMenuItemService.updateCustomisation(
        orderMenuItem.getId(),
        customisation
    );

    assertEquals(orderMenuItem.getId(), updated.getId());
    assertEquals(customisation, updated.getCustomisation());
  }

  @Test
  void testGetCustomisation() {
    OrderMenuItem orderMenuItem = createOrderMenuItem();
    orderMenuItem.setCustomisation("1231321313131");
    orderMenuItem = orderMenuItemRepository.save(orderMenuItem);

    String customisation = orderMenuItemService.getCustomisation(
        orderMenuItem.getId());

    assertEquals(orderMenuItem.getCustomisation(), customisation);
  }

  private Customer insertCustomer() {
    Customer customer = userFactory.customer();
    customer.setName("Name");
    customer.setEmail("email@example.com");
    customer.setPassword("Password123");
    return userInfoRepository.save(customer);
  }

  private Order insertOrder() {
    Order order = new Order();
    order.setStatus(OrderStatus.ORDERED);
    order.setTableNumber(123L);
    order.setCustomer(insertCustomer());
    return orderRepository.save(order);
  }

  private MenuItem insertMenuItem() {
    MenuItem menuItem = new MenuItem();
    menuItem.setName("Menu Item");
    menuItem.setDescription("Description");
    menuItem.setCalories(100L);
    menuItem.setPrice(1000L);
    menuItem.setCostToCreate(500L);
    menuItem.setStock(5L);
    return menuItemRepository.save(menuItem);
  }

  private OrderMenuItem createOrderMenuItem() {
    OrderMenuItem orderMenuItem = new OrderMenuItem();
    orderMenuItem.setOrder(insertOrder());
    orderMenuItem.setMenuItem(insertMenuItem());
    orderMenuItem.setQuantity(123L);
    return orderMenuItem;
  }
}
