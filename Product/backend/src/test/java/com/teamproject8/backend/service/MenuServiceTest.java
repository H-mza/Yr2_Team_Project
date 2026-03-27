package com.teamproject8.backend.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.teamproject8.backend.filter.MenuFilter;
import com.teamproject8.backend.models.MenuItem;
import com.teamproject8.backend.repository.MenuItemRepository;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

/**
 * This class contains the test suite for the MenuService class.
 */
@ExtendWith(MockitoExtension.class)
@Transactional
@ActiveProfiles("test")
public class MenuServiceTest {

  @Mock
  private MenuItemRepository repository;

  @InjectMocks
  private MenuService service;

  @SuppressWarnings("unchecked")
  @Test
  void getItemsFilteredByCategoryServiceTest() {
    // Test 1
    MenuFilter filter = new MenuFilter();
    List<Long> temp = new ArrayList<>();
    temp.add(1L);
    filter.setCategoryIds(temp);

    List<MenuItem> expected = List.of(new MenuItem());
    when(repository.findAll(any(Specification.class))).thenReturn(expected);

    List<MenuItem> result = service.getMenuItems(filter);

    assertEquals(expected, result);
    verify(repository).findAll(any(Specification.class));
  }

  @SuppressWarnings("unchecked")
  @Test
  void getItemsFilteredByAllergenServiceTest() {
    // Test 2
    MenuFilter filter = new MenuFilter();
    List<Long> temp = new ArrayList<>();
    temp.add(1L);
    filter.setAllergenIds(temp);

    List<MenuItem> expected = List.of(new MenuItem());
    when(repository.findAll(any(Specification.class))).thenReturn(expected);

    List<MenuItem> result = service.getMenuItems(filter);

    assertEquals(expected, result);
    verify(repository).findAll(any(Specification.class));
  }

  @SuppressWarnings("unchecked")
  @Test
  void getItemsFilteredByDietaryRestrictionServiceTest() {
    // Test 3
    MenuFilter filter = new MenuFilter();
    List<Long> temp = new ArrayList<>();
    temp.add(1L);
    filter.setCategoryIds(temp);

    List<MenuItem> expected = List.of(new MenuItem());
    when(repository.findAll(any(Specification.class))).thenReturn(expected);

    List<MenuItem> result = service.getMenuItems(filter);

    assertEquals(expected, result);
    verify(repository).findAll(any(Specification.class));
  }

  @SuppressWarnings("unchecked")
  @Test
  void getItemsUnfilteredServiceTest() {
    // Test 4
    MenuFilter filter = new MenuFilter();

    List<MenuItem> expected = List.of(new MenuItem());
    when(repository.findAll(any(Specification.class))).thenReturn(expected);

    List<MenuItem> result = service.getMenuItems(filter);

    assertEquals(expected, result);
    verify(repository).findAll(any(Specification.class));
  }

}
