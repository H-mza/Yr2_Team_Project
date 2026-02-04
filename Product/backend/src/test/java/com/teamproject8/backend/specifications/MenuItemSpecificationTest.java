package com.teamproject8.backend.specifications;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.teamproject8.backend.models.Allergen;
import com.teamproject8.backend.models.DietaryRestriction;
import com.teamproject8.backend.models.MenuCategory;
import com.teamproject8.backend.models.MenuItem;
import com.teamproject8.backend.repository.MenuItemRepository;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.data.jpa.domain.Specification;

/**
 * This class contains the test suite for the MenuItem specification.
 */
@DataJpaTest
public class MenuItemSpecificationTest {

  @Autowired
  private MenuItemRepository repository;
  @Autowired
  private TestEntityManager entityManager;

  @Test
  void filterByCategoryTest() {
    // Test 1
    MenuCategory category = new MenuCategory();
    entityManager.persist(category);
    MenuItem item = new MenuItem(null, "Pizza", "A pizza", (double) 100, 1000L, 1L);
    item.setMenuCategory(category);
    entityManager.persist(item);
    entityManager.flush();

    List<Long> categoryIds = new ArrayList<>();
    categoryIds.add(category.getId());
    Specification<MenuItem> spec = MenuItemSpecifications.hasCategory(categoryIds);
    List<MenuItem> results = repository.findAll(spec);
    assertEquals("Pizza", results.get(0).getName());
  }

  @Test
  void filterByAllergenTest() {
    // Test 2
    Allergen allergy = new Allergen();
    entityManager.persist(allergy);
    MenuItem item = new MenuItem(null, "Pizza", "A pizza", (double) 100, 1000L, 1L);
    List<Allergen> allergens = new ArrayList<>();
    allergens.add(allergy);
    item.setAllergens(allergens);
    entityManager.persist(item);
    entityManager.flush();

    List<Long> allergyIds = new ArrayList<>();
    allergyIds.add(allergy.getId());
    Specification<MenuItem> spec = MenuItemSpecifications.hasAllergen(allergyIds);
    List<MenuItem> results = repository.findAll(spec);
    assertEquals("Pizza", results.get(0).getName());
  }

  @Test
  void filterByDietaryRestrictionTest() {
    // Test 3
    DietaryRestriction restriction = new DietaryRestriction();
    entityManager.persist(restriction);
    MenuItem item = new MenuItem(null, "Pizza", "A pizza", (double) 100, 1000L, 1L);
    List<DietaryRestriction> restrictions = new ArrayList<>();
    restrictions.add(restriction);
    item.setDietaryRestrictions(restrictions);
    entityManager.persist(item);
    entityManager.flush();

    List<Long> restrictionIds = new ArrayList<>();
    restrictionIds.add(restriction.getId());
    Specification<MenuItem> spec =
        MenuItemSpecifications.hasDietaryRestriction(restrictionIds);
    List<MenuItem> results = repository.findAll(spec);
    assertEquals("Pizza", results.get(0).getName());
  }
}
