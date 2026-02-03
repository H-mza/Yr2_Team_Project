package com.teamproject8.backend.filter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

public class MenuFilterTest {

  @Test
  void menuFilterTest() {
    // Test 1
    MenuFilter tempMenuFilter = new MenuFilter();
    tempMenuFilter.setCategoryId(1L);
    tempMenuFilter.setAllergenId(1L);
    tempMenuFilter.setRestrictionId(1L);
    assertEquals(1L, tempMenuFilter.getCategoryId());
    assertEquals(1L, tempMenuFilter.getAllergenId());
    assertEquals(1L, tempMenuFilter.getRestrictionId());
  }
}
