package com.teamproject8.backend.models;

import static org.junit.jupiter.api.Assertions.assertEquals;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

public class OrderTest {

  @Test
  void orderTest() {
    //Test 1
    Order order = new Order();
    order.setId(1L);
    order.setCustomerId(1L);
    order.setTableNumber(1L);
    LocalDateTime created = LocalDateTime.now();
    order.setCreationTime(created);
    order.setStatus("In progress");
    assertEquals(1L,order.getId());
    assertEquals(1L,order.getCustomerId());
    assertEquals(1L,order.getTableNumber());
    assertEquals(created, order.getCreationTime());
    assertEquals("In progress",order.getStatus());
  }

  void orderTest2() {
    //Test 2
    LocalDateTime created = LocalDateTime.now();
    Order order = new Order(1L,1L,created,1L,"In progress");
    assertEquals(1L,order.getId());
    assertEquals(1L,order.getCustomerId());
    assertEquals(1L,order.getTableNumber());
    assertEquals(created, order.getCreationTime());
    assertEquals("In progress",order.getStatus());
  }
}
