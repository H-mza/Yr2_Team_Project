package com.teamproject8.backend.service;

import com.teamproject8.backend.dto.MenuCategoryDto;
import com.teamproject8.backend.mapper.MenuCategoryMapper;
import com.teamproject8.backend.models.MenuCategory;
import com.teamproject8.backend.repository.MenuCategoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for MenuCategoryService.
 */
@SpringBootTest()
@AutoConfigureMockMvc()
@Transactional
@ActiveProfiles("test")
public class MenuCategoryServiceTest {

  @Autowired
  private MenuCategoryRepository menuCategoryRepository;
  @Autowired
  private MenuCategoryService menuCategoryService;

  private final MenuCategoryMapper menuItemMapper = new MenuCategoryMapper();

  private final List<MenuCategory> menuCategories = new ArrayList<>();

  @BeforeEach
  public void beforeEach() {
    menuCategories.clear();
    for (int i = 0; i < 10; i++) {
      MenuCategory menuCategory = new MenuCategory();
      menuCategory.setName("MenuCategory #" + i);
      menuCategory.setDisplayOrder((long) i);
      menuCategories.add(menuCategory);
    }
  }

  @Test
  public void testAdd() {
    MenuCategory menuCategory = menuCategories.getFirst();
    MenuCategory added = menuCategoryService.add(menuCategory);

    assertMenuCategoriesEqual(menuCategory, added);
    MenuCategory saved = menuCategoryRepository.findByName(added.getName()).get();
    assertNotNull(saved);
    assertMenuCategoriesEqual(menuCategory, saved);
  }

  @Test
  public void testGetAll() {
    insertMenuCategories();

    List<MenuCategory> getAll = menuCategoryService.getAll();

    assertEquals(menuCategories.size(), getAll.size());

    for (int i = 0; i < menuCategories.size(); i++) {
      assertMenuCategoriesEqual(menuCategories.get(i), getAll.get(i));
    }
  }

  @Test
  public void testGet() {
    insertMenuCategories();

    MenuCategory menuCategory = menuCategoryRepository.findByName(
        menuCategories.getFirst().getName()).get();
    MenuCategory get = menuCategoryService.get(menuCategory.getId());

    assertMenuCategoriesEqual(menuCategory, get);
  }

  @Test
  public void testUpdate() {
    insertMenuCategories();

    MenuCategory menuCategory = menuCategoryRepository.findByName(
        menuCategories.getFirst().getName()).get();

    MenuCategoryDto menuCategoryDto = new MenuCategoryDto(
        null,
        "Updated name",
        12L
    );

    MenuCategory updated = menuCategoryService.update(menuCategory.getId(), menuCategoryDto);
    assertEquals(menuCategoryDto.name(), updated.getName());
    assertEquals(menuCategoryDto.displayOrder(), updated.getDisplayOrder());
    MenuCategory saved = menuCategoryRepository.findByName(updated.getName()).get();
    assertEquals(menuCategoryDto.displayOrder(), saved.getDisplayOrder());
  }

  @Test
  public void testDelete() {
    insertMenuCategories();

    MenuCategory menuCategory = menuCategoryRepository.findByName(
        menuCategories.getFirst().getName()).get();

    menuCategoryService.delete(menuCategory.getId());

    assertTrue(menuCategoryRepository.findById(menuCategory.getId()).isEmpty());
  }

  private void insertMenuCategories() {
    for (MenuCategory menuCategory : menuCategories) {
      menuCategoryRepository.save(menuCategory);
    }
  }
  
  private void assertMenuCategoriesEqual(MenuCategory a, MenuCategory b) {
    assertEquals(a.getName(), b.getName());
    assertEquals(a.getDisplayOrder(), b.getDisplayOrder());
  }
}
