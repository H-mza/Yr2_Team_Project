package com.teamproject8.backend.specifications;

import static org.junit.jupiter.api.Assertions.assertEquals;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.data.jpa.domain.Specification;
import com.teamproject8.backend.models.MenuCategory;
import com.teamproject8.backend.models.MenuItem;
import com.teamproject8.backend.repository.MenuItemRepository;

@DataJpaTest
public class MenuItemSpecificationTest {

  @Autowired
  private MenuItemRepository repository;
  private TestEntityManager entityManager;

  @Test
  void filterByCategoryTest() {
    // Test 1
    MenuCategory category = new MenuCategory(1L, "Main", 0L);
    entityManager.persist(category);
    MenuItem item = new MenuItem(0L, "Pizza", "A pizza", (double) 100, 1000L, 1L);
    entityManager.persist(item);
    entityManager.flush();

    Specification<MenuItem> spec = MenuItemSpecifications.hasCategory(category.getId());
    List<MenuItem> results = repository.findAll(spec);
    assertEquals("Burger", results.get(0).getName());
  }

}
