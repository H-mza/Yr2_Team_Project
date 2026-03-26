package com.teamproject8.backend.models;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDateTime;
import java.util.ArrayList;
import org.junit.jupiter.api.Test;
import com.teamproject8.backend.models.enums.OrderStatus;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

@Transactional
@ActiveProfiles("test")
public class OrderTest {

  @Test
  void orderTest() {
    // Test 1
    // Tests getters and setters
    Order order = new Order();
    OrderStatus status = OrderStatus.ORDERED;
    Customer customer = new Customer();
    WaiterStaff staff = new WaiterStaff();
    order.setId(1L);
    order.setCustomer(customer);
    order.setTableNumber(1L);
    LocalDateTime created = LocalDateTime.now();
    order.setCreationTime(created);
    order.setStatus(status);
    order.setWaiter(staff);
    assertEquals(1L, order.getId());
    assertEquals(customer, order.getCustomer());
    assertEquals(1L, order.getTableNumber());
    assertEquals(created, order.getCreationTime());
    assertEquals(status, order.getStatus());
    assertEquals(staff, order.getWaiter());
  }

  @Test
  void orderTest2() {
    // Test 2
    // Tests constructor
    LocalDateTime created = LocalDateTime.now();
    OrderStatus status = OrderStatus.ORDERED;
    Customer customer = new Customer();
    Order order = new Order(1L, customer, created, 1L, status);
    assertEquals(1L, order.getId());
    assertEquals(customer, order.getCustomer());
    assertEquals(1L, order.getTableNumber());
    assertEquals(created, order.getCreationTime());
    assertEquals(status, order.getStatus());
  }

  @Test
  void orderTest3() {
    // Test 3 (Updated after test 4)
    // Tests getPrice
    Order order = new Order();
    MenuItem item1 = new MenuItem(1L, "Pizza", "A pizza", 1520L, 200L, 50L);
    MenuItem item2 = new MenuItem(1L, "Pizza", "A pizza", 1520L, 200L, 50L);
    order.addItem(item1);
    order.addItem(item2);
    assertEquals(3040L, order.getPrice());
  }

  @Test
  void orderTest4() {
    // Test 4
    // Tests add and remove menuItems
    Order order = new Order();
    MenuItem item = new MenuItem();
    order.addItem(item);
    assertEquals(item, order.getOrderMenuItems().get(0).getMenuItem());
    order.removeItem(item);
    assertEquals(0, order.getOrderMenuItems().size());

  }
}
