package com.teamproject8.backend.filter;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

/**
 * This class contains the test suite for MenuFilter.
 */
@Transactional
@ActiveProfiles("test")
public class MenuFilterTest {

  @Test
  void menuFilterTest() {
    // Test 1
    MenuFilter tempMenuFilter = new MenuFilter();
    List<Long> temp = new ArrayList<>();
    temp.add(1L);
    tempMenuFilter.setCategoryIds(temp);
    tempMenuFilter.setAllergenIds(temp);
    tempMenuFilter.setRestrictionIds(temp);
    assertEquals(temp, tempMenuFilter.getCategoryIds());
    assertEquals(temp, tempMenuFilter.getAllergenIds());
    assertEquals(temp, tempMenuFilter.getRestrictionIds());
  }
}
