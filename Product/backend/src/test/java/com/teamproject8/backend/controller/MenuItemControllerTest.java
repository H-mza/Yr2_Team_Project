package com.teamproject8.backend.controller;

import com.teamproject8.backend.dto.MenuItemDto;
import com.teamproject8.backend.mapper.MenuItemMapper;
import com.teamproject8.backend.models.Allergen;
import com.teamproject8.backend.models.DietaryRestriction;
import com.teamproject8.backend.models.MenuItem;
import com.teamproject8.backend.repository.AllergenRepository;
import com.teamproject8.backend.repository.DietaryRestrictionRepository;
import com.teamproject8.backend.repository.MenuItemRepository;
import com.teamproject8.backend.models.MenuCategory;
import com.teamproject8.backend.repository.MenuCategoryRepository;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for MenuItemController.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@AutoConfigureMockMvc(addFilters = false)
@Transactional
@ActiveProfiles("test")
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

  @Autowired
  private MenuItemMapper menuItemMapper;

  private List<MenuItem> storedMenuItems;
  private DietaryRestriction dietaryRestriction;
  private Allergen allergen;

  @BeforeEach
  void beforeEach() {
    storedMenuItems = new ArrayList<>();

    MenuItem menuItem1 = new MenuItem();
    menuItem1.setName("Burger");
    menuItem1.setDescription("It's a burger.");
    menuItem1.setPrice(735L);
    menuItem1.setCostToCreate(500L);
    menuItem1.setCalories(1231L);
    menuItem1.setStock(3L);
    menuItem1.setDietaryRestrictions(new ArrayList<>());
    menuItem1.setAllergens(new ArrayList<>());
    menuItem1.setMenuCategory(null);
    menuItem1 = menuItemRepository.save(menuItem1);
    storedMenuItems.add(menuItem1);

    MenuItem menuItem2 = new MenuItem();
    menuItem2.setName("Chips");
    menuItem2.setDescription("Chips.");
    menuItem2.setPrice(300L);
    menuItem2.setCostToCreate(100L);
    menuItem2.setCalories(100L);
    menuItem2.setStock(6L);
    menuItem2.setDietaryRestrictions(new ArrayList<>());
    menuItem2.setAllergens(new ArrayList<>());
    menuItem2.setMenuCategory(null);
    menuItem2 = menuItemRepository.save(menuItem2);
    storedMenuItems.add(menuItem2);

    MenuItem menuItem3 = new MenuItem();
    menuItem3.setName("Steak");
    menuItem3.setDescription("It's a steak.");
    menuItem3.setPrice(1599L);
    menuItem3.setCostToCreate(800L);
    menuItem3.setCalories(800L);
    menuItem3.setStock(25L);
    menuItem3.setDietaryRestrictions(new ArrayList<>());
    menuItem3.setAllergens(new ArrayList<>());
    menuItem3.setMenuCategory(null);
    menuItem3 = menuItemRepository.save(menuItem3);
    storedMenuItems.add(menuItem3);

    dietaryRestriction = new DietaryRestriction();
    dietaryRestriction.setName("Gluten");
    dietaryRestriction = dietaryRestrictionRepository.save(dietaryRestriction);

    allergen = new Allergen();
    allergen.setName("Nuts");
    allergen = allergenRepository.save(allergen);
  }

  @Test
  void addMenuItemTest() throws Exception {

    String name = "Pizza";
    String description = "It's a pizza.";
    Long price = 1034L;
    Long ctc = 500L;
    Long calories = 345L;
    Long stock = 10L;

    MenuItem menuItem = new MenuItem();
    menuItem.setName(name);
    menuItem.setDescription(description);
    menuItem.setPrice(price);
    menuItem.setCostToCreate(ctc);
    menuItem.setCalories(calories);
    menuItem.setStock(stock);

    MvcResult action = mockMvc.perform(
            MockMvcRequestBuilders.post("/menu-item").contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(menuItem)).accept(MediaType.APPLICATION_JSON))
        .andReturn();

    assertEquals(HttpStatus.OK.value(), action.getResponse().getStatus());

    menuItem = menuItemMapper.toMenuItem(
        objectMapper.readValue(action.getResponse().getContentAsString(), MenuItemDto.class));

    assertEquals(name, menuItem.getName());
    assertEquals(description, menuItem.getDescription());
    assertEquals(price, menuItem.getPrice());
    assertEquals(ctc, menuItem.getCostToCreate());
    assertEquals(calories, menuItem.getCalories());
    assertEquals(stock, menuItem.getStock());
  }

  @Test
  void getMenuItemsTest() throws Exception {

    Map<String, String> params = new HashMap<>();

    MvcResult action = mockMvc.perform(
            MockMvcRequestBuilders.get("/menu-item").contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(params)).accept(MediaType.APPLICATION_JSON))
        .andReturn();

    List<MenuItemDto> menuItemDtos =
        objectMapper.readValue(action.getResponse().getContentAsString(), new TypeReference<>() {
        });
    List<MenuItem> menuItems = menuItemDtos.
        stream().
        map(menuItemMapper::toMenuItem)
        .toList();

    assertEquals(storedMenuItems.size(), menuItems.size());

    for (int i = 0; i < menuItems.size(); i++) {
      assertEquals(storedMenuItems.get(i).getId(), menuItems.get(i).getId());
      assertEquals(storedMenuItems.get(i).getName(), menuItems.get(i).getName());
      assertEquals(storedMenuItems.get(i).getDescription(), menuItems.get(i).getDescription());
      assertEquals(storedMenuItems.get(i).getPrice(), menuItems.get(i).getPrice());
      assertEquals(storedMenuItems.get(i).getCostToCreate(), menuItems.get(i).getCostToCreate());
      assertEquals(storedMenuItems.get(i).getCalories(), menuItems.get(i).getCalories());
      assertEquals(storedMenuItems.get(i).getStock(), menuItems.get(i).getStock());
    }
  }

  @Test
  void getMenuItemTest() throws Exception {

    MenuItem menuItem = storedMenuItems.getFirst();

    MvcResult action = mockMvc.perform(
            MockMvcRequestBuilders.get("/menu-item/" + menuItem.getId())
                .accept(MediaType.APPLICATION_JSON))
        .andReturn();

    MenuItemDto menuItemDto = objectMapper.readValue(
        action.getResponse().getContentAsString(), MenuItemDto.class);

    assertEquals(menuItem.getId(), menuItemDto.id());
    assertEquals(menuItem.getName(), menuItemDto.name());
    assertEquals(menuItem.getDescription(), menuItemDto.description());
    assertEquals(menuItem.getPrice(), menuItemDto.price());
    assertEquals(menuItem.getCostToCreate(), menuItemDto.costToCreate());
    assertEquals(menuItem.getCalories(), menuItemDto.calories());
    assertEquals(menuItem.getStock(), menuItemDto.stock());
  }

  @Test
  void updateMenuItemTest() throws Exception {

    String newDescription = "This is the new description";

    MenuItem existingMenuItem = storedMenuItems.getFirst();
    existingMenuItem.setDescription(newDescription);

    MvcResult action = mockMvc.perform(
        MockMvcRequestBuilders.put("/menu-item/" + existingMenuItem.getId())
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(existingMenuItem))
            .accept(MediaType.APPLICATION_JSON)).andReturn();

    assertEquals(HttpStatus.OK.value(), action.getResponse().getStatus());

    MenuItem menuItem = menuItemMapper.toMenuItem(
        objectMapper.readValue(action.getResponse().getContentAsString(), MenuItemDto.class));

    assertEquals(existingMenuItem.getId(), menuItem.getId());
    assertEquals(existingMenuItem.getName(), menuItem.getName());
    assertEquals(newDescription, menuItem.getDescription());
    assertEquals(existingMenuItem.getPrice(), menuItem.getPrice());
    assertEquals(existingMenuItem.getCostToCreate(), menuItem.getCostToCreate());
    assertEquals(existingMenuItem.getCalories(), menuItem.getCalories());
    assertEquals(existingMenuItem.getStock(), menuItem.getStock());
  }

  @Test
  void updateMenuItemStockTest() throws Exception {

    MenuItem existingMenuItem = storedMenuItems.getFirst();
    Long newStock = 1_000_000L;

    Map<String, String> params = new HashMap<>();
    params.put("id", existingMenuItem.getId().toString());
    params.put("stock", newStock.toString());

    MvcResult action = mockMvc.perform(
            MockMvcRequestBuilders.patch("/menu-item/" + existingMenuItem.getId() + "/stock")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(params)).accept(MediaType.APPLICATION_JSON))
        .andReturn();

    assertEquals(HttpStatus.OK.value(), action.getResponse().getStatus());

    MenuItem menuItem = menuItemMapper.toMenuItem(
        objectMapper.readValue(action.getResponse().getContentAsString(), MenuItemDto.class));

    assertEquals(existingMenuItem.getId(), menuItem.getId());
    assertEquals(existingMenuItem.getName(), menuItem.getName());
    assertEquals(existingMenuItem.getDescription(), menuItem.getDescription());
    assertEquals(existingMenuItem.getPrice(), menuItem.getPrice());
    assertEquals(existingMenuItem.getCostToCreate(), menuItem.getCostToCreate());
    assertEquals(existingMenuItem.getCalories(), menuItem.getCalories());
    assertEquals(newStock, menuItem.getStock());
  }

  @Test
  void deleteMenuItemTest() throws Exception {

    MenuItem existingMenuItem = storedMenuItems.getFirst();
    Long id = existingMenuItem.getId();

    mockMvc.perform(MockMvcRequestBuilders.delete("/menu-item/" + id)).andReturn();

    assertThrows(RuntimeException.class, () -> menuItemRepository.findById(id).orElseThrow());
  }

  @Test
  void addDietaryRestrictionTest() throws Exception {

    MenuItem existingMenuItem = storedMenuItems.getFirst();
    Long menuItemId = existingMenuItem.getId();
    Long dietaryRestrictionId = dietaryRestriction.getId();

    int curSize = existingMenuItem.getDietaryRestrictions().size();

    MvcResult action = mockMvc.perform(MockMvcRequestBuilders.post(
            "/menu-item/" + menuItemId + "/dietary-restriction/" + dietaryRestrictionId)
        .accept(MediaType.APPLICATION_JSON)).andReturn();

    MenuItem menuItem = menuItemMapper.toMenuItem(
        objectMapper.readValue(action.getResponse().getContentAsString(), MenuItemDto.class));

    assertEquals(curSize + 1,  menuItem.getDietaryRestrictions().size());
    assertDoesNotThrow(() -> {
      for (DietaryRestriction menuItemDietaryRestriction : menuItem.getDietaryRestrictions()) {
        if (menuItemDietaryRestriction.getId().equals(dietaryRestrictionId)) {
          return;
        }
      }
      throw new Exception();
    });
  }

  @Test
  void deleteDietaryRestrictionTest() throws Exception {

    addDietaryRestrictionTest();

    MenuItem existingMenuItem = storedMenuItems.getFirst();
    existingMenuItem.setDietaryRestrictions(new ArrayList<>());
    existingMenuItem.getDietaryRestrictions().add(dietaryRestriction);
    menuItemRepository.save(existingMenuItem);

    int curSize = existingMenuItem.getDietaryRestrictions().size();

    Long menuItemId = existingMenuItem.getId();
    Long dietaryRestrictionId = dietaryRestriction.getId();

    MvcResult action = mockMvc.perform(MockMvcRequestBuilders.delete(
            "/menu-item/" + menuItemId + "/dietary-restriction/" + dietaryRestrictionId)
        .accept(MediaType.APPLICATION_JSON)).andReturn();

    MenuItem menuItem = menuItemMapper.toMenuItem(
        objectMapper.readValue(action.getResponse().getContentAsString(), MenuItemDto.class));

    assertEquals(curSize - 1, menuItem.getDietaryRestrictions().size());
    assertDoesNotThrow(() -> {
      for (DietaryRestriction menuItemDietaryRestriction : menuItem.getDietaryRestrictions()) {
        if (menuItemDietaryRestriction.getId().equals(dietaryRestrictionId)) {
          throw new Exception();
        }
      }
    });
  }

  @Test
  void addAllergenTest() throws Exception {

    MenuItem existingMenuItem = storedMenuItems.getFirst();
    Long menuItemId = existingMenuItem.getId();
    Long allergenId = allergen.getId();

    int curSize = existingMenuItem.getAllergens().size();

    MvcResult action = mockMvc.perform(MockMvcRequestBuilders.post(
            "/menu-item/" + menuItemId + "/allergen/" + allergenId)
        .accept(MediaType.APPLICATION_JSON)).andReturn();

    MenuItem menuItem = menuItemMapper.toMenuItem(
        objectMapper.readValue(action.getResponse().getContentAsString(), MenuItemDto.class));

    assertEquals(curSize + 1, menuItem.getAllergens().size());
    assertDoesNotThrow(() -> {
      for (Allergen menuItemAllergen : menuItem.getAllergens()) {
        if (menuItemAllergen.getId().equals(allergenId)) {
          return;
        }
      }
      throw new Exception();
    });
  }

  @Test
  void deleteAllergenTest() throws Exception {

    addAllergenTest();

    MenuItem existingMenuItem = storedMenuItems.getFirst();
    existingMenuItem.setAllergens(new ArrayList<>());
    existingMenuItem.getAllergens().add(allergen);
    menuItemRepository.save(existingMenuItem);

    Long menuItemId = existingMenuItem.getId();
    Long allergenId = allergen.getId();

    int curSize = existingMenuItem.getAllergens().size();

    MvcResult action = mockMvc.perform(MockMvcRequestBuilders.delete(
            "/menu-item/" + menuItemId + "/allergen/" + allergenId)
        .accept(MediaType.APPLICATION_JSON)).andReturn();

    MenuItem menuItem = menuItemMapper.toMenuItem(
        objectMapper.readValue(action.getResponse().getContentAsString(), MenuItemDto.class));

    assertEquals(curSize - 1, menuItem.getAllergens().size());
    assertDoesNotThrow(() -> {
      for (Allergen menuItemAllergen : menuItem.getAllergens()) {
        if (menuItemAllergen.getId().equals(allergenId)) {
          throw new Exception();
        }
      }
    });
  }

  @Test
  void addMenuCategoryToMenuItemTest() throws Exception {
    MenuCategory category = new MenuCategory();
    category.setName("Entrees");
    category = menuCategoryRepository.save(category);
    MenuItem menuItem = storedMenuItems.getFirst();
    MvcResult action =
        mockMvc.perform(
                MockMvcRequestBuilders
                    .post("/menu-item/" + menuItem.getId() + "/menu-category/" + category.getId()))
            .andReturn();
    assertEquals(HttpStatus.OK.value(), action.getResponse().getStatus());
    assertEquals(category.getId(),
        menuItemRepository.findById(menuItem.getId()).orElseThrow().getMenuCategory().getId());
    MenuItem updated = menuItemMapper.toMenuItem(
        objectMapper.readValue(action.getResponse().getContentAsString(), MenuItemDto.class));
    assertEquals(category.getId(), updated.getMenuCategory().getId());
  }

  @Test
  void removeMenuCategoryFromMenuItemTest() throws Exception {
    MenuCategory category = new MenuCategory();
    category.setName("Mains");
    category = menuCategoryRepository.save(category);
    MenuItem menuItem = storedMenuItems.getFirst();
    menuItem.setMenuCategory(category);
    menuItemRepository.save(menuItem);
    MvcResult action =
        mockMvc.perform(
                MockMvcRequestBuilders
                    .delete("/menu-item/" + menuItem.getId() + "/menu-category"))
            .andReturn();
    assertEquals(HttpStatus.OK.value(), action.getResponse().getStatus());
    MenuItem updated = menuItemMapper.toMenuItem(
        objectMapper.readValue(action.getResponse().getContentAsString(), MenuItemDto.class));
    assertNull(updated.getMenuCategory());
  }

  @Test
  void uploadImage_returnsOk() throws Exception {

    MenuItem menuItem = new MenuItem();
    menuItem.setName("Burger");
    menuItem.setDescription("Test");
    menuItem.setPrice(500L);
    menuItem.setCalories(500L);
    menuItem.setStock(10L);

    menuItem = menuItemRepository.save(menuItem);

    MockMultipartFile file =
        new MockMultipartFile("image", "test.png", "image/png", "test image".getBytes());

    mockMvc.perform(multipart("/menu-item/" + menuItem.getId() + "/image").file(file))
        .andExpect(status().isOk());
  }

  @Test
  void getRecommendedPriceTest() throws Exception {
    MenuItem burger = storedMenuItems.get(0);
    Long expectedPrice = burger.getRecommendedPrice();

    MvcResult action = mockMvc
        .perform(MockMvcRequestBuilders.get("/menu-item/" + burger.getId() + "/recommended-price")
            .contentType(MediaType.APPLICATION_JSON).accept(MediaType.APPLICATION_JSON))
        .andReturn();

    assertEquals(HttpStatus.OK.value(), action.getResponse().getStatus());

    Long returnedPrice =
        objectMapper.readValue(action.getResponse().getContentAsString(), Long.class);
    assertEquals(expectedPrice, returnedPrice);
  }

  @Test
  void getRecommendedPriceNotFoundTest() throws Exception {

    long id = 999999L;

    MvcResult action = mockMvc
        .perform(MockMvcRequestBuilders.get("/menu-item/" + id + "/recommended-price")
            .contentType(MediaType.APPLICATION_JSON).accept(MediaType.APPLICATION_JSON))
        .andReturn();

    assertEquals(HttpStatus.NOT_FOUND.value(), action.getResponse().getStatus());
  }
}
