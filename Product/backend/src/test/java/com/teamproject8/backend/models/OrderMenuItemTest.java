package com.teamproject8.backend.models;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

@Transactional
@ActiveProfiles("test")
public class OrderMenuItemTest {
  @Test
  void OrderMenuItemTest1() {
    // Test 1
    // Tests hashcode and equals.
    Order order1 = new Order();
    order1.setId(1L);
    MenuItem item1 = new MenuItem();
    item1.setId(2L);

    Order order2 = new Order();
    order2.setId(1L);
    MenuItem item2 = new MenuItem();
    item2.setId(2L);

    OrderMenuItem omi1 = new OrderMenuItem(order1, item1, 3L);
    OrderMenuItem omi2 = new OrderMenuItem(order2, item2, 5L);

    assertEquals(omi1, omi2);
    assertEquals(omi1.hashCode(), omi2.hashCode());
  }

  @Test
  void OrderMenuItemTest2() {
    // Test 2
    // Tests hashcode and equals when orders aren't the same.
    Order order1 = new Order();
    order1.setId(1L);
    Order order2 = new Order();
    order2.setId(2L);
    MenuItem item = new MenuItem();
    item.setId(1L);

    OrderMenuItem a = new OrderMenuItem(order1, item, 1L);
    OrderMenuItem b = new OrderMenuItem(order2, item, 1L);

    assertNotEquals(a, b);
  }
}
