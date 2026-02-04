package com.teamproject8.backend.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.jpa.domain.Specification;
import com.teamproject8.backend.filter.MenuFilter;
import com.teamproject8.backend.models.MenuItem;
import com.teamproject8.backend.repository.MenuItemRepository;
import com.teamproject8.backend.service.MenuService;

@ExtendWith(MockitoExtension.class)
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
    when(repository.findAll((Specification<MenuItem>) any())).thenReturn(expected);

    List<MenuItem> result = service.getMenuItems(filter);

    assertEquals(expected, result);
    verify(repository).findAll((Specification<MenuItem>) any());
  }

}
