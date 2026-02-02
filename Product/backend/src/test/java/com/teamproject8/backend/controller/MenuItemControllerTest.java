package com.teamproject8.backend.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.teamproject8.backend.models.MenuItem;
import com.teamproject8.backend.repository.MenuItemRepository;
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
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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

  private List<MenuItem> storedMenuItems;

  @BeforeEach
  void beforeEach() {
    menuItemRepository.deleteAll();

    storedMenuItems = new ArrayList<>();

    MenuItem menuItem1 = new MenuItem();
    menuItem1.setName("Burger");
    menuItem1.setDescription("It's a burger.");
    menuItem1.setPrice(7.35);
    menuItem1.setCalories(1231L);
    menuItem1.setStock(3L);
    menuItem1 = menuItemRepository.save(menuItem1);
    storedMenuItems.add(menuItem1);

    MenuItem menuItem2 = new MenuItem();
    menuItem2.setName("Chips");
    menuItem2.setDescription("Chips.");
    menuItem2.setPrice(3.00);
    menuItem2.setCalories(100L);
    menuItem2.setStock(6L);
    menuItem2 = menuItemRepository.save(menuItem2);
    storedMenuItems.add(menuItem2);

    MenuItem menuItem3 = new MenuItem();
    menuItem3.setName("Steak");
    menuItem3.setDescription("It's a steak.");
    menuItem3.setPrice(15.99);
    menuItem3.setCalories(800L);
    menuItem3.setStock(25L);
    menuItem3 = menuItemRepository.save(menuItem3);
    storedMenuItems.add(menuItem3);
  }

  @Test
  void addMenuItemTest() throws Exception {

    String name = "Pizza";
    String description = "It's a pizza.";
    Double price = 10.34;
    Long calories = 345L;
    Long stock = 10L;

    Map<String, String> params = new HashMap<>();
    params.put("name", name);
    params.put("description", description);
    params.put("price", price.toString());
    params.put("calories", calories.toString());
    params.put("stock", stock.toString());

    MvcResult action = mockMvc.perform(
            MockMvcRequestBuilders.post("/menu/addMenuItem").contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(params)).accept(MediaType.APPLICATION_JSON))
        .andReturn();

    assertEquals(HttpStatus.OK.value(), action.getResponse().getStatus());

    MenuItem menuItem =
        objectMapper.readValue(action.getResponse().getContentAsString(), MenuItem.class);

    assertEquals(name, menuItem.getName());
    assertEquals(description, menuItem.getDescription());
    assertEquals(price, menuItem.getPrice());
    assertEquals(calories, menuItem.getCalories());
    assertEquals(stock, menuItem.getStock());
  }

  @Test
  void getMenuItemsTest() throws Exception {

    Map<String, String> params = new HashMap<>();

    MvcResult action = mockMvc.perform(
            MockMvcRequestBuilders.get("/menu/getMenuItems").contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(params)).accept(MediaType.APPLICATION_JSON))
        .andReturn();

    List<MenuItem> menuItems = objectMapper.readValue(action.getResponse().getContentAsString(),
        new TypeReference<List<MenuItem>>() {
        });

    assertEquals(storedMenuItems.size(), menuItems.size());

    for (int i = 0; i < menuItems.size(); i++) {
      assertEquals(storedMenuItems.get(i).getId(), menuItems.get(i).getId());
      assertEquals(storedMenuItems.get(i).getName(), menuItems.get(i).getName());
      assertEquals(storedMenuItems.get(i).getDescription(), menuItems.get(i).getDescription());
      assertEquals(storedMenuItems.get(i).getPrice(), menuItems.get(i).getPrice());
      assertEquals(storedMenuItems.get(i).getCalories(), menuItems.get(i).getCalories());
      assertEquals(storedMenuItems.get(i).getStock(), menuItems.get(i).getStock());
    }
  }

  @Test
  void updateMenuItemTest() throws Exception {

    MenuItem existingMenuItem = storedMenuItems.getFirst();
    String newDescription = "This is the new description";

    Map<String, String> params = new HashMap<>();
    params.put("id", existingMenuItem.getId().toString());
    params.put("name", existingMenuItem.getName());
    params.put("description", newDescription);
    params.put("price", existingMenuItem.getPrice().toString());
    params.put("calories", existingMenuItem.getCalories().toString());
    params.put("stock", existingMenuItem.getStock().toString());

    MvcResult action = mockMvc.perform(
            MockMvcRequestBuilders.put("/menu/updateMenuItem").contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(params)).accept(MediaType.APPLICATION_JSON))
        .andReturn();

    assertEquals(HttpStatus.OK.value(), action.getResponse().getStatus());

    MenuItem menuItem =
        objectMapper.readValue(action.getResponse().getContentAsString(), MenuItem.class);

    assertEquals(existingMenuItem.getId(), menuItem.getId());
    assertEquals(existingMenuItem.getName(), menuItem.getName());
    assertEquals(newDescription, menuItem.getDescription());
    assertEquals(existingMenuItem.getPrice(), menuItem.getPrice());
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

    MvcResult action = mockMvc.perform(MockMvcRequestBuilders.patch("/menu/updateMenuItemStock")
        .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(params))
        .accept(MediaType.APPLICATION_JSON)).andReturn();

    assertEquals(HttpStatus.OK.value(), action.getResponse().getStatus());

    MenuItem menuItem =
        objectMapper.readValue(action.getResponse().getContentAsString(), MenuItem.class);

    assertEquals(existingMenuItem.getId(), menuItem.getId());
    assertEquals(existingMenuItem.getName(), menuItem.getName());
    assertEquals(existingMenuItem.getDescription(), menuItem.getDescription());
    assertEquals(existingMenuItem.getPrice(), menuItem.getPrice());
    assertEquals(existingMenuItem.getCalories(), menuItem.getCalories());
    assertEquals(newStock, menuItem.getStock());
  }

  @Test
  void deleteMenuItemTest() throws Exception {

    MenuItem existingMenuItem = storedMenuItems.getFirst();
    Long id = existingMenuItem.getId();

    Map<String, String> params = new HashMap<>();
    params.put("id", id.toString());

    MvcResult action = mockMvc.perform(MockMvcRequestBuilders.delete("/menu/deleteMenuItem")
        .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(params))
        .accept(MediaType.APPLICATION_JSON)).andReturn();

    assertThrows(RuntimeException.class, () -> menuItemRepository.findById(id).orElseThrow());
  }
}
