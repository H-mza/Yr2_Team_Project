package com.teamproject8.backend.models;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import org.junit.jupiter.api.Test;

public class MenuItemTest {
  @Test
  void getRecommendedPriceTest() {
    MenuItem menuItem = new MenuItem();
    menuItem.setCostToCreate(500L);
    assertEquals(1250L, menuItem.getRecommendedPrice());
  }

  @Test
  void getRecommendedPriceUsesCeilingForFractionalMinimum() {
    MenuItem menuItem = new MenuItem();
    menuItem.setCostToCreate(101L);
    assertEquals(253L, menuItem.getRecommendedPrice());
  }

  @Test
  void getRecommendedPriceNullWhenNoCost() {
    MenuItem menuItem = new MenuItem();
    menuItem.setCostToCreate(null);
    assertNull(menuItem.getRecommendedPrice());
  }
}
