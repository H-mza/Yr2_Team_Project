package com.teamproject8.backend.controller;

import com.teamproject8.backend.models.Allergen;
import com.teamproject8.backend.repository.AllergenRepository;
import com.teamproject8.backend.models.DietaryRestriction;
import com.teamproject8.backend.models.MenuItem;
import com.teamproject8.backend.repository.DietaryRestrictionRepository;
import com.teamproject8.backend.repository.MenuItemRepository;
import com.teamproject8.backend.models.MenuCategory;
import com.teamproject8.backend.repository.MenuCategoryRepository;
import static org.junit.jupiter.api.Assertions.assertNull;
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

import static org.junit.jupiter.api.Assertions.*;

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

  private List<MenuItem> storedMenuItems;
  private DietaryRestriction dietaryRestriction;

  @Autowired
  private MenuCategoryRepository menuCategoryRepository;

  @BeforeEach
  void beforeEach() {
    menuItemRepository.deleteAll();
    dietaryRestrictionRepository.deleteAll();
    allergenRepository.deleteAll();

    storedMenuItems = new ArrayList<>();

    MenuItem menuItem1 = new MenuItem();
    menuItem1.setName("Burger");
    menuItem1.setDescription("It's a burger.");
    menuItem1.setPrice(7.35);
    menuItem1.setCalories(1231L);
    menuItem1.setStock(3L);
    menuItem1.setDietaryRestrictions(new ArrayList<>());
    menuItem1 = menuItemRepository.save(menuItem1);
    storedMenuItems.add(menuItem1);

    MenuItem menuItem2 = new MenuItem();
    menuItem2.setName("Chips");
    menuItem2.setDescription("Chips.");
    menuItem2.setPrice(3.00);
    menuItem2.setCalories(100L);
    menuItem2.setStock(6L);
    menuItem2.setDietaryRestrictions(new ArrayList<>());
    menuItem2 = menuItemRepository.save(menuItem2);
    storedMenuItems.add(menuItem2);

    MenuItem menuItem3 = new MenuItem();
    menuItem3.setName("Steak");
    menuItem3.setDescription("It's a steak.");
    menuItem3.setPrice(15.99);
    menuItem3.setCalories(800L);
    menuItem3.setStock(25L);
    menuItem3.setDietaryRestrictions(new ArrayList<>());
    menuItem3 = menuItemRepository.save(menuItem3);
    storedMenuItems.add(menuItem3);

    dietaryRestriction = new DietaryRestriction();
    dietaryRestriction.setName("Gluten");
    dietaryRestriction = dietaryRestrictionRepository.save(dietaryRestriction);
  }

  // explained tests above unchanged ...

  @Test
  void addAllergenToMenuItemTest() throws Exception {

    Allergen allergen = new Allergen();
    allergen.setName("Peanuts");
    allergen = allergenRepository.save(allergen);

    MenuItem existingMenuItem = storedMenuItems.getFirst();

    MvcResult action =
        mockMvc.perform(
            MockMvcRequestBuilders
                .post("/menu-item/" + existingMenuItem.getId()
                    + "/allergen/" + allergen.getId())
                .accept(MediaType.APPLICATION_JSON))
            .andReturn();

    assertEquals(HttpStatus.OK.value(), action.getResponse().getStatus());

    MenuItem updated =
        objectMapper.readValue(action.getResponse().getContentAsString(), MenuItem.class);

    assertEquals(1, updated.getAllergens().size());
    assertEquals(allergen.getId(), updated.getAllergens().getFirst().getId());
  }

  @Test
  void removeAllergenFromMenuItemTest() throws Exception {

    Allergen allergen = new Allergen();
    allergen.setName("Milk");
    allergen = allergenRepository.save(allergen);

    MenuItem existingMenuItem = storedMenuItems.getFirst();
    existingMenuItem.setAllergens(List.of(allergen));
    menuItemRepository.save(existingMenuItem);

    MvcResult action =
        mockMvc.perform(
            MockMvcRequestBuilders
                .delete("/menu-item/" + existingMenuItem.getId()
                    + "/allergen/" + allergen.getId())
                .accept(MediaType.APPLICATION_JSON))
            .andReturn();

    assertEquals(HttpStatus.OK.value(), action.getResponse().getStatus());

    MenuItem updated =
        objectMapper.readValue(action.getResponse().getContentAsString(), MenuItem.class);

    assertTrue(updated.getAllergens().isEmpty());
  }
}
