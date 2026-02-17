package com.teamproject8.backend.controller;

import com.teamproject8.backend.models.Allergen;
import com.teamproject8.backend.models.DietaryRestriction;
import com.teamproject8.backend.models.MenuCategory;
import com.teamproject8.backend.models.MenuItem;
import com.teamproject8.backend.repository.AllergenRepository;
import com.teamproject8.backend.repository.DietaryRestrictionRepository;
import com.teamproject8.backend.repository.MenuCategoryRepository;
import com.teamproject8.backend.repository.MenuItemRepository;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

/**
 * Unit tests for MenuItemController.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@AutoConfigureMockMvc
public class MenuItemControllerTest {

  @Autowired
  private MockMvc mockMvc;
  @Autowired
  private ObjectMapper objectMapper;

  @Autowired
  private MenuItemRepository menuItemRepository;
  @Autowired
  private DietaryRestrictionRepository dietaryRestrictionRepository;
  @Autowired
  private AllergenRepository allergenRepository;
  @Autowired
  private MenuCategoryRepository menuCategoryRepository;

  private List<MenuItem> storedMenuItems;
  private List<Allergen> storedAllergens;
  private DietaryRestriction dietaryRestriction;

  @BeforeEach
  void beforeEach() {
    menuItemRepository.deleteAll();
    dietaryRestrictionRepository.deleteAll();
    allergenRepository.deleteAll();

    storedMenuItems = new ArrayList<>();
    storedAllergens = new ArrayList<>();

    MenuItem menuItem1 = new MenuItem();
    menuItem1.setName("Burger");
    menuItem1.setDescription("It's a burger.");
    menuItem1.setPrice(7.35);
    menuItem1.setCalories(1231L);
    menuItem1.setStock(3L);
    menuItem1.setDietaryRestrictions(new ArrayList<>());
    menuItem1 = menuItemRepository.save(menuItem1);
    storedMenuItems.add(menuItem1);

    dietaryRestriction = new DietaryRestriction();
    dietaryRestriction.setName("Gluten");
    dietaryRestriction = dietaryRestrictionRepository.save(dietaryRestriction);

    Allergen allergen1 = new Allergen();
    allergen1.setName("Peanuts");
    allergen1 = allergenRepository.save(allergen1);
    storedAllergens.add(allergen1);

    Allergen allergen2 = new Allergen();
    allergen2.setName("Gluten");
    allergen2 = allergenRepository.save(allergen2);
    storedAllergens.add(allergen2);
  }

  @Test
  void addMenuItemTest() throws Exception {
    String name = "Pizza";
    String description = "It's a pizza.";
    Double price = 10.34;
    Long calories = 345L;
    Long stock = 10L;

    MenuItem menuItem = new MenuItem();
    menuItem.setName(name);
    menuItem.setDescription(description);
    menuItem.setPrice(price);
    menuItem.setCalories(calories);
    menuItem.setStock(stock);

    MvcResult action = mockMvc
        .perform(MockMvcRequestBuilders.post("/menu-item").contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(menuItem)).accept(MediaType.APPLICATION_JSON))
        .andReturn();

    assertEquals(HttpStatus.OK.value(), action.getResponse().getStatus());

    menuItem = objectMapper.readValue(action.getResponse().getContentAsString(), MenuItem.class);

    assertEquals(name, menuItem.getName());
    assertEquals(description, menuItem.getDescription());
    assertEquals(price, menuItem.getPrice());
    assertEquals(calories, menuItem.getCalories());
    assertEquals(stock, menuItem.getStock());
  }

  @Test
  void addAllergenToMenuItemTest() throws Exception {
    MenuItem existingMenuItem = storedMenuItems.get(0);
    Allergen allergen = storedAllergens.get(0);

    MvcResult action = mockMvc.perform(MockMvcRequestBuilders
        .post("/menu-item/" + existingMenuItem.getId() + "/allergen/" + allergen.getId())
        .accept(MediaType.APPLICATION_JSON)).andReturn();

    MenuItem updated =
        objectMapper.readValue(action.getResponse().getContentAsString(), MenuItem.class);

    assertTrue(updated.getAllergens().stream().anyMatch(a -> a.getId().equals(allergen.getId())));
  }

  @Test
  void removeAllergenFromMenuItemTest() throws Exception {
    MenuItem existingMenuItem = storedMenuItems.get(0);
    Allergen allergen = storedAllergens.get(1);
    existingMenuItem.setAllergens(List.of(allergen));
    menuItemRepository.save(existingMenuItem);

    MvcResult action = mockMvc.perform(MockMvcRequestBuilders
        .delete("/menu-item/" + existingMenuItem.getId() + "/allergen/" + allergen.getId())
        .accept(MediaType.APPLICATION_JSON)).andReturn();

    MenuItem updated =
        objectMapper.readValue(action.getResponse().getContentAsString(), MenuItem.class);
    assertTrue(updated.getAllergens().isEmpty());
    }

  @Test
  void addMenuCategoryToMenuItemTest() throws Exception {
    MenuCategory category = new MenuCategory();
    category.setName("Entrees");
    category = menuCategoryRepository.save(category);
    MenuItem menuItem = storedMenuItems.get(0);

    assertEquals(HttpStatus.OK.value(),
        mockMvc
            .perform(MockMvcRequestBuilders
                .post("/menu-item/" + menuItem.getId() + "/menu-category/" + category.getId()))
            .andReturn().getResponse().getStatus());

    assertEquals(category.getId(),
        menuItemRepository.findById(menuItem.getId()).orElseThrow().getMenuCategory().getId());
  }

  @Test
  void removeMenuCategoryFromMenuItemTest() throws Exception {
    MenuCategory category = new MenuCategory();
    category.setName("Mains");
    category = menuCategoryRepository.save(category);
    MenuItem menuItem = storedMenuItems.get(0);
    menuItem.setMenuCategory(category);
    menuItemRepository.save(menuItem);

    MvcResult action = mockMvc
        .perform(MockMvcRequestBuilders
            .delete("/menu-item/" + menuItem.getId() + "/menu-category/" + category.getId()))
        .andReturn();

    MenuItem updated =
        objectMapper.readValue(action.getResponse().getContentAsString(), MenuItem.class);
    assertNull(updated.getMenuCategory());
  }

  @Test
  void addDietaryRestrictionTest() throws Exception {
    MenuItem existingMenuItem = storedMenuItems.get(0);
    Long menuItemId = existingMenuItem.getId();
    Long dietaryRestrictionId = dietaryRestriction.getId();

    MvcResult action = mockMvc.perform(MockMvcRequestBuilders
        .post("/menu-item/" + menuItemId + "/dietary-restriction/" + dietaryRestrictionId)
        .accept(MediaType.APPLICATION_JSON)).andReturn();

    MenuItem updated =
        objectMapper.readValue(action.getResponse().getContentAsString(), MenuItem.class);

    assertEquals(existingMenuItem.getDietaryRestrictions().size() + 1,
        updated.getDietaryRestrictions().size());
    assertDoesNotThrow(() -> {
      for (DietaryRestriction dr : updated.getDietaryRestrictions()) {
        if (dr.getId().equals(dietaryRestrictionId))
          return;
      }
      throw new Exception();
    });
  }

  @Test
  void deleteDietaryRestrictionTest() throws Exception {
    addDietaryRestrictionTest();

    MenuItem existingMenuItem = storedMenuItems.get(0);
    existingMenuItem.setDietaryRestrictions(List.of(dietaryRestriction));
    menuItemRepository.save(existingMenuItem);

    Long menuItemId = existingMenuItem.getId();
    Long dietaryRestrictionId = dietaryRestriction.getId();

    MvcResult action = mockMvc.perform(MockMvcRequestBuilders
        .delete("/menu-item/" + menuItemId + "/dietary-restriction/" + dietaryRestrictionId)
        .accept(MediaType.APPLICATION_JSON)).andReturn();

    MenuItem updated =
        objectMapper.readValue(action.getResponse().getContentAsString(), MenuItem.class);
    assertEquals(existingMenuItem.getDietaryRestrictions().size() - 1,
        updated.getDietaryRestrictions().size());
  }

  @Test
  void removeAllergenTest() throws Exception {
    Allergen allergen = storedAllergens.get(0);
    MenuItem menuItem = storedMenuItems.get(0);
    menuItem.setAllergens(new ArrayList<>(List.of(allergen)));
    menuItemRepository.save(menuItem);

    MvcResult result = mockMvc.perform(MockMvcRequestBuilders
        .delete("/menu-item/" + menuItem.getId() + "/allergen/" + allergen.getId())
        .accept(MediaType.APPLICATION_JSON)).andReturn();

    MenuItem updated =
        objectMapper.readValue(result.getResponse().getContentAsString(), MenuItem.class);
    assertTrue(updated.getAllergens().isEmpty(), "Allergens list should be empty after removal");
  }

  @Test
  void addMenuItemAllergenRelationTest() throws Exception {
    MenuItem menuItem = storedMenuItems.get(0);
    Allergen allergen = storedAllergens.get(0);

    MvcResult result = mockMvc.perform(MockMvcRequestBuilders
        .post("/menu-item/" + menuItem.getId() + "/allergen/" + allergen.getId())
        .accept(MediaType.APPLICATION_JSON)).andReturn();

    MenuItem response =
        objectMapper.readValue(result.getResponse().getContentAsString(), MenuItem.class);
    assertTrue(response.getAllergens().stream().anyMatch(a -> a.getId().equals(allergen.getId())));
  }
}
