package com.teamproject8.backend.models;

import static org.junit.jupiter.api.Assertions.assertEquals;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import com.teamproject8.backend.models.enums.OrderStatus;

public class OrderTest {

  @Test
  void orderTest() {
    //Test 1
    Order order = new Order();
    OrderStatus status = OrderStatus.ORDERED;
    Customer customer = new Customer();
    order.setId(1L);
    order.setCustomer(customer);
    order.setTableNumber(1L);
    LocalDateTime created = LocalDateTime.now();
    order.setCreationTime(created);
    order.setStatus(status);
    assertEquals(1L,order.getId());
    assertEquals(customer, order.getCustomer());
    assertEquals(1L,order.getTableNumber());
    assertEquals(created, order.getCreationTime());
    assertEquals(status,order.getStatus());
  }

  @Test
  void orderTest2() {
    //Test 2
    LocalDateTime created = LocalDateTime.now();
    OrderStatus status = OrderStatus.ORDERED;
    Customer customer = new Customer();
    Order order = new Order(1L, customer, created, 1L, status);
    assertEquals(1L,order.getId());
    assertEquals(customer, order.getCustomer());
    assertEquals(1L,order.getTableNumber());
    assertEquals(created, order.getCreationTime());
    assertEquals(status,order.getStatus());
  }

  @Test
  void orderTest3() {
    // Test 3
    LocalDateTime created = LocalDateTime.now();
    OrderStatus status = OrderStatus.ORDERED;
    Customer customer = new Customer();
    Order order = new Order(1L, customer, created, 1L, status);
    MenuItem item1 = new MenuItem(1L, "Pizza", "A pizza", 15.2, 200L, 50L);
    MenuItem item2 = new MenuItem(1L, "Pizza", "A pizza", 15.4, 200L, 50L);
    assertEquals(30.6, order.getPrice());
  }
}
