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
    order.setId(1L);
    order.setCustomerId(1L);
    order.setTableNumber(1L);
    LocalDateTime created = LocalDateTime.now();
    order.setCreationTime(created);
    order.setStatus(status);
    assertEquals(1L,order.getId());
    assertEquals(1L,order.getCustomerId());
    assertEquals(1L,order.getTableNumber());
    assertEquals(created, order.getCreationTime());
    assertEquals(status,order.getStatus());
  }

  void orderTest2() {
    //Test 2
    LocalDateTime created = LocalDateTime.now();
    OrderStatus status = OrderStatus.ORDERED;
    Order order = new Order(1L,1L,created,1L,status);
    assertEquals(1L,order.getId());
    assertEquals(1L,order.getCustomerId());
    assertEquals(1L,order.getTableNumber());
    assertEquals(created, order.getCreationTime());
    assertEquals(status,order.getStatus());
  }
}
