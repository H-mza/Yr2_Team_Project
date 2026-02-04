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

  private MenuCategory createCategory() {
    MenuCategory category = new MenuCategory();
    entityManager.persist(category);
    return category;
  }

  private Allergen createAllergen() {
    Allergen allergy = new Allergen();
    entityManager.persist(allergy);
    return allergy;
  }

  private DietaryRestriction createRestriction() {
    DietaryRestriction restriction = new DietaryRestriction();
    entityManager.persist(restriction);
    return restriction;
  }

  private MenuItem createMenuItem(String name) {
    MenuItem item = new MenuItem(null, name, "Blank", (double) 100, 100L, 1L);
    entityManager.persist(item);
    return item;
  }

  @Test
  void filterByCategoryTest() {
    // Test 1
    MenuCategory category = createCategory();
    MenuItem item = createMenuItem("Pizza");
    item.setMenuCategory(category);
    entityManager.flush();

    Specification<MenuItem> spec = MenuItemSpecifications.hasCategory(List.of(category.getId()));

    List<MenuItem> results = repository.findAll(spec);
    assertEquals("Pizza", results.get(0).getName());
  }

  @Test
  void filterByAllergenTest() {
    // Test 2
    Allergen allergen = createAllergen();
    MenuItem item = createMenuItem("Pizza");
    item.setAllergens(List.of(allergen));
    entityManager.flush();

    Specification<MenuItem> spec = MenuItemSpecifications.hasAllergen(List.of(allergen.getId()));

    List<MenuItem> results = repository.findAll(spec);
    assertEquals("Pizza", results.get(0).getName());
  }

  @Test
  void filterByRestrictionTest() {
    // Test 3
    DietaryRestriction restriction = createRestriction();
    MenuItem item = createMenuItem("Pizza");
    item.setDietaryRestrictions(List.of(restriction));
    entityManager.flush();

    Specification<MenuItem> spec =
        MenuItemSpecifications.hasDietaryRestriction(List.of(restriction.getId()));

    List<MenuItem> results = repository.findAll(spec);
    assertEquals("Pizza", results.get(0).getName());
  }

  @Test
  void filterByCategoryAndAllergen() {
    // Test 4
    MenuCategory category = createCategory();
    Allergen allergen = createAllergen();

    MenuItem item = createMenuItem("Pizza");
    item.setMenuCategory(category);
    item.setAllergens(List.of(allergen));
    entityManager.flush();

    Specification<MenuItem> spec =
        Specification.where(MenuItemSpecifications.hasCategory(List.of(category.getId())))
            .and(MenuItemSpecifications.hasAllergen(List.of(allergen.getId())));

    List<MenuItem> results = repository.findAll(spec);
    assertEquals("Pizza", results.get(0).getName());
  }

  @Test
  void filterByCategoryAndRestriction() {
    // Test 5
    MenuCategory category = createCategory();
    DietaryRestriction restriction = createRestriction();

    MenuItem item = createMenuItem("Pizza");
    item.setMenuCategory(category);
    item.setDietaryRestrictions(List.of(restriction));
    entityManager.flush();

    Specification<MenuItem> spec =
        Specification.where(MenuItemSpecifications.hasCategory(List.of(category.getId())))
            .and(MenuItemSpecifications.hasDietaryRestriction(List.of(restriction.getId())));

    List<MenuItem> results = repository.findAll(spec);
    assertEquals("Pizza", results.get(0).getName());
  }

  @Test
  void filterByAllergenAndRestriction() {
    // Test 6
    Allergen allergen = createAllergen();
    DietaryRestriction restriction = createRestriction();

    MenuItem item = createMenuItem("Pizza");
    item.setAllergens(List.of(allergen));
    item.setDietaryRestrictions(List.of(restriction));
    entityManager.flush();

    Specification<MenuItem> spec =
        Specification.where(MenuItemSpecifications.hasAllergen(List.of(allergen.getId())))
            .and(MenuItemSpecifications.hasDietaryRestriction(List.of(restriction.getId())));

    List<MenuItem> results = repository.findAll(spec);
    assertEquals("Pizza", results.get(0).getName());
  }

  @Test
  void filterByAllThree() {
    // Test 7
    MenuCategory category = createCategory();
    Allergen allergen = createAllergen();
    DietaryRestriction restriction = createRestriction();

    MenuItem item = createMenuItem("Pizza");
    item.setMenuCategory(category);
    item.setAllergens(List.of(allergen));
    item.setDietaryRestrictions(List.of(restriction));
    entityManager.flush();

    Specification<MenuItem> spec =
        Specification.where(MenuItemSpecifications.hasCategory(List.of(category.getId())))
            .and(MenuItemSpecifications.hasAllergen(List.of(allergen.getId())))
            .and(MenuItemSpecifications.hasDietaryRestriction(List.of(restriction.getId())));

    List<MenuItem> results = repository.findAll(spec);
    assertEquals("Pizza", results.get(0).getName());
  }

  @Test
  void emptyListDoesNotFilter() {
    // Test 8
    createMenuItem("Pizza");
    entityManager.flush();

    Specification<MenuItem> spec = MenuItemSpecifications.hasCategory(new ArrayList<>());

    List<MenuItem> results = repository.findAll(spec);
    assertEquals(1, results.size());
  }

  @Test
  void nullListDoesNotFilter() {
    // Test 9
    createMenuItem("Pizza");
    entityManager.flush();

    Specification<MenuItem> spec = MenuItemSpecifications.hasCategory(null);

    List<MenuItem> results = repository.findAll(spec);
    assertEquals(1, results.size());
  }

  @Test
  void noFiltersReturnsAllItems() {
    // Test 10
    createMenuItem("Pizza");
    createMenuItem("Burger");
    entityManager.flush();

    Specification<MenuItem> spec = (root, query, cb) -> null;

    List<MenuItem> results = repository.findAll(spec);
    assertEquals(2, results.size());
  }

}
