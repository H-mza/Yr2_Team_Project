package com.teamproject8.backend.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.teamproject8.backend.dto.MenuItemDto;
import com.teamproject8.backend.mapper.AllergenMapper;
import com.teamproject8.backend.mapper.DietaryRestrictionMapper;
import com.teamproject8.backend.mapper.MenuCategoryMapper;
import com.teamproject8.backend.mapper.MenuItemMapper;
import com.teamproject8.backend.models.Allergen;
import com.teamproject8.backend.models.DietaryRestriction;
import com.teamproject8.backend.models.MenuCategory;
import com.teamproject8.backend.models.MenuItem;
import com.teamproject8.backend.repository.AllergenRepository;
import com.teamproject8.backend.repository.DietaryRestrictionRepository;
import com.teamproject8.backend.repository.MenuCategoryRepository;
import com.teamproject8.backend.repository.MenuItemRepository;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

/**
 * Unit tests for MenuItemService.
 */
@SpringBootTest()
@AutoConfigureMockMvc()
@Transactional
@ActiveProfiles("test")
public class MenuItemServiceTest {

  @Autowired
  private MenuItemRepository menuItemRepository;
  @Autowired
  private DietaryRestrictionRepository dietaryRestrictionRepository;
  @Autowired
  private MenuCategoryRepository menuCategoryRepository;
  @Autowired
  private AllergenRepository allergenRepository;
  @Autowired
  private MenuItemService menuItemService;

  private final MenuItemMapper menuItemMapper = new MenuItemMapper(
      new MenuCategoryMapper(),
      new AllergenMapper(),
      new DietaryRestrictionMapper()
  );

  private final List<MenuItem> menuItems = new ArrayList<>();

  @BeforeEach
  public void beforeEach() {
    for (int i = 0; i < 10; i++) {
      MenuItem menuItem = new MenuItem();
      menuItem.setName("Menu Item #" + i);
      menuItem.setDescription("Description #" + i);
      menuItem.setCalories(100L * i);
      menuItem.setPrice(1000L * i);
      menuItem.setCostToCreate(500L * i);
      menuItem.setStock(5L * i);
      menuItems.add(menuItem);
    }
  }

  @Test
  public void testAdd() {
    MenuItem menuItem = menuItems.getFirst();
    MenuItem added = menuItemService.add(menuItem);

    assertMenuItemsEqual(menuItem, added);
    MenuItem saved = menuItemRepository.findByName(added.getName()).get();
    assertNotNull(saved);
    assertMenuItemsEqual(menuItem, saved);
  }

  @Test
  public void testGetAll() {
    insertMenuItems();

    List<MenuItem> getAll = menuItemService.getAll();

    assertEquals(menuItems.size(), getAll.size());

    for (int i = 0; i < menuItems.size(); i++) {
      assertMenuItemsEqual(menuItems.get(i), getAll.get(i));
    }
  }

  @Test
  public void testGet() {
    insertMenuItems();

    MenuItem menuItem = menuItemRepository.findByName(
        menuItems.getFirst().getName()).get();
    MenuItem get = menuItemService.get(menuItem.getId());

    assertMenuItemsEqual(menuItem, get);
  }

  @Test
  public void testGetRecommendedPrice() {
    insertMenuItems();

    MenuItem menuItem = menuItemRepository.findByName(
        menuItems.getFirst().getName()).get();

    assertEquals(menuItems.getFirst().getRecommendedPrice(),
        menuItem.getRecommendedPrice());
  }

  @Test
  public void testUpdate() {
    insertMenuItems();

    MenuItem menuItem = menuItemRepository.findByName(
        menuItems.getFirst().getName()).get();

    MenuItemDto menuItemDto = new MenuItemDto(
        null,
        "Updated name",
        "Updated description",
        100241L,
        214242L,
        2444L,
        412L,
        null,
        null,
        null,
        null
    );

    MenuItem updated = menuItemService.update(menuItem.getId(), menuItemDto);
    assertMenuItemsEqual(menuItemMapper.toMenuItem(menuItemDto), updated);
    MenuItem saved = menuItemRepository.findByName(updated.getName()).get();
    assertMenuItemsEqual(menuItemMapper.toMenuItem(menuItemDto), saved);
  }

  @Test
  public void testUpdateStock() {
    insertMenuItems();

    MenuItem menuItem = menuItemRepository.findByName(
        menuItems.getFirst().getName()).get();

    Long newStock = 1412412L;

    MenuItem updated = menuItemService.updateStock(menuItem.getId(), newStock);
    assertEquals(newStock, updated.getStock());
    MenuItem saved = menuItemRepository.findByName(updated.getName()).get();
    assertEquals(newStock, saved.getStock());
  }

  @Test
  public void testDelete() {
    insertMenuItems();

    MenuItem menuItem = menuItemRepository.findByName(
        menuItems.getFirst().getName()).get();

    menuItemService.delete(menuItem.getId());

    assertTrue(menuItemRepository.findById(menuItem.getId()).isEmpty());
  }

  @Test
  public void testAddMenuCategory() {
    insertMenuItems();
    insertOthers();

    MenuCategory menuCategory = menuCategoryRepository.findAll().getFirst();

    MenuItem menuItem = menuItemRepository.findByName(
        menuItems.getFirst().getName()).get();

    MenuItem updated = menuItemService.addMenuCategory(menuItem.getId(), menuCategory.getId());
    assertEquals(menuCategory.getId(), updated.getMenuCategory().getId());
    MenuItem saved = menuItemRepository.findByName(updated.getName()).get();
    assertEquals(menuCategory.getId(), saved.getMenuCategory().getId());
  }

  @Test
  public void testRemoveMenuCategory() {
    insertMenuItems();
    insertOthers();
    createRelations();

    MenuItem menuItem = menuItemRepository.findByName(
        menuItems.getFirst().getName()).get();

    MenuItem updated = menuItemService.removeMenuCategory(menuItem.getId());
    assertNull(updated.getMenuCategory());
    MenuItem saved = menuItemRepository.findByName(updated.getName()).get();
    assertNull(saved.getMenuCategory());
  }

  @Test
  public void testAddAllergen() {
    insertMenuItems();
    insertOthers();

    Allergen allergen = allergenRepository.findAll().getFirst();

    MenuItem menuItem = menuItemRepository.findByName(
        menuItems.getFirst().getName()).get();

    MenuItem updated = menuItemService.addAllergen(menuItem.getId(), allergen.getId());
    assertEquals(allergen.getId(), updated.getAllergens().getFirst().getId());
    assertEquals(1, updated.getAllergens().size());
    MenuItem saved = menuItemRepository.findByName(updated.getName()).get();
    assertEquals(allergen.getId(), saved.getAllergens().getFirst().getId());
    assertEquals(1, saved.getAllergens().size());
  }

  @Test
  public void testRemoveAllergen() {
    insertMenuItems();
    insertOthers();
    createRelations();

    MenuItem menuItem = menuItemRepository.findByName(
        menuItems.getFirst().getName()).get();

    Allergen allergen = menuItem.getAllergens().getFirst();

    MenuItem updated = menuItemService.removeAllergen(menuItem.getId(), allergen.getId());
    assertEquals(0, updated.getAllergens().size());
    assertFalse(updated.getAllergens().contains(allergen));
    MenuItem saved = menuItemRepository.findByName(updated.getName()).get();
    assertEquals(0, saved.getAllergens().size());
    assertFalse(saved.getAllergens().contains(allergen));
  }

  @Test
  public void testAddDietaryRestriction() {
    insertMenuItems();
    insertOthers();

    DietaryRestriction dietaryRestriction = dietaryRestrictionRepository.findAll().getFirst();

    MenuItem menuItem = menuItemRepository.findByName(
        menuItems.getFirst().getName()).get();

    MenuItem updated = menuItemService.addDietaryRestriction(menuItem.getId(), dietaryRestriction.getId());
    assertEquals(dietaryRestriction.getId(), updated.getDietaryRestrictions().getFirst().getId());
    assertEquals(1, updated.getDietaryRestrictions().size());
    MenuItem saved = menuItemRepository.findByName(updated.getName()).get();
    assertEquals(dietaryRestriction.getId(), saved.getDietaryRestrictions().getFirst().getId());
    assertEquals(1, saved.getDietaryRestrictions().size());
  }

  @Test
  public void testRemoveDietaryRestriction() {
    insertMenuItems();
    insertOthers();
    createRelations();

    MenuItem menuItem = menuItemRepository.findByName(
        menuItems.getFirst().getName()).get();

    DietaryRestriction dietaryRestriction = menuItem.getDietaryRestrictions().getFirst();

    MenuItem updated = menuItemService.removeDietaryRestriction(menuItem.getId(), dietaryRestriction.getId());
    assertEquals(0, updated.getDietaryRestrictions().size());
    MenuItem saved = menuItemRepository.findByName(updated.getName()).get();
    assertFalse(updated.getDietaryRestrictions().contains(dietaryRestriction));
    assertEquals(0, saved.getDietaryRestrictions().size());
    assertFalse(saved.getDietaryRestrictions().contains(dietaryRestriction));
  }

  @Test
  public void testUploadImage() {
    insertMenuItems();

    MenuItem menuItem = menuItemRepository.findByName(
        menuItems.getFirst().getName()).get();

    MockMultipartFile file = new MockMultipartFile(
        "image", "test.png", "image/png", "test image".getBytes());
    String imageUrl = "/target/images/menu-item/" + file.getOriginalFilename();

    MenuItem updated = menuItemService.uploadImage(menuItem.getId(), file);
    assertEquals(imageUrl, updated.getImageUrl());
    MenuItem saved = menuItemRepository.findByName(updated.getName()).get();
    assertEquals(imageUrl, saved.getImageUrl());
  }

  private void assertMenuItemsEqual(MenuItem a, MenuItem b) {
    assertEquals(a.getName(), b.getName());
    assertEquals(a.getDescription(), b.getDescription());
    assertEquals(a.getCalories(), b.getCalories());
    assertEquals(a.getPrice(), b.getPrice());
    assertEquals(a.getCostToCreate(), b.getCostToCreate());
    assertEquals(a.getStock(), b.getStock());
  }

  private void insertMenuItems() {
    for (MenuItem menuItem : menuItems) {
      menuItemRepository.save(menuItem);
    }
  }

  private void insertOthers() {
    Allergen allergen = new Allergen();
    allergen.setName("Allergen");
    allergenRepository.save(allergen);

    DietaryRestriction dietaryRestriction = new DietaryRestriction();
    dietaryRestriction.setName("Dietary Restriction");
    dietaryRestrictionRepository.save(dietaryRestriction);

    MenuCategory menuCategory = new MenuCategory();
    menuCategory.setName("Menu Category");
    menuCategory.setDisplayOrder(1L);
    menuCategoryRepository.save(menuCategory);
  }

  private void createRelations() {
    for (MenuItem menuItem : menuItemRepository.findAll()) {
      menuItem.setMenuCategory(menuCategoryRepository.findAll().getFirst());
      menuItem.setAllergens(new ArrayList<>(List.of(
          allergenRepository.findAll().getFirst())));
      menuItem.setDietaryRestrictions(new ArrayList<>(List.of(
          dietaryRestrictionRepository.findAll().getFirst())));
      menuItemRepository.save(menuItem);
    }
  }
}
