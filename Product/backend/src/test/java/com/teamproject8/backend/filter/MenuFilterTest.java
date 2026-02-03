package com.teamproject8.backend.filter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

public class MenuFilterTest {

  @Test
  void menuFilterTest() {
    // Test 1
    MenuFilter tempMenuFilter = new MenuFilter();
    tempMenuFilter.setCategoryId(1);
    tempMenuFilter.setAllergenId(1);
    tempMenuFilter.setRestrictionId(1);
    assertEquals(1, tempMenuFilter.getCategoryId());
    assertEquals(1, tempMenuFilter.getAllergenId());
    assertEquals(1, tempMenuFilter.getRestrictionId());
  }
}
