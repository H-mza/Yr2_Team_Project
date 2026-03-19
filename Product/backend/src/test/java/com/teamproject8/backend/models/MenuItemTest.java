package com.teamproject8.backend.models;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

public class MenuItemTest {
  @Test
  void getRecommendedPriceTest() {
    MenuItem menuItem = new MenuItem();
    menuItem.setCostToCreate(500L);
    assertEquals(1250L, menuItem.getRecommendedPrice());
  }
}
