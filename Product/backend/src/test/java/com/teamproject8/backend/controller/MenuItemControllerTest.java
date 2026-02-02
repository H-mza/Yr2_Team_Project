package com.teamproject8.backend.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.teamproject8.backend.models.MenuItem;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import tools.jackson.databind.ObjectMapper;
import java.util.HashMap;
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

  @Test
  void addMenuItemTest() throws Exception {

    Long id = 123L;
    String name = "Pizza";
    String description = "It's a pizza.";
    Double price = 10.34;
    Long calories = 345L;
    Long stock = 10L;

    Map<String, String> params = new HashMap<>();
    params.put("id", id.toString());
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

    assertEquals(id, menuItem.getId());
    assertEquals(name, menuItem.getName());
    assertEquals(description, menuItem.getDescription());
    assertEquals(price, menuItem.getPrice());
    assertEquals(calories, menuItem.getCalories());
    assertEquals(stock, menuItem.getStock());
  }
}
