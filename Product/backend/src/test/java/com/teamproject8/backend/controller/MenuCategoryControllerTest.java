package com.teamproject8.backend.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import com.teamproject8.backend.models.MenuCategory;
import com.teamproject8.backend.repository.MenuCategoryRepository;
import java.util.ArrayList;
import java.util.List;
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

import tools.jackson.databind.ObjectMapper;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@AutoConfigureMockMvc
public class MenuCategoryControllerTest {

  @Autowired
  private MockMvc mockMvc;

  @Autowired
  private ObjectMapper objectMapper;

  @Autowired
  private MenuCategoryRepository menuCategoryRepository;

  private List<MenuCategory> storedCategories;

  @BeforeEach
  void beforeEach() {
    menuCategoryRepository.deleteAll();
    storedCategories = new ArrayList<>();
  }

  @Test
  void addMenuCategoryTest() throws Exception {
    String name = "Drinks";
    MenuCategory category = new MenuCategory();
    category.setName(name);
    MvcResult action = mockMvc
        .perform(MockMvcRequestBuilders.post("/menu-category")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(category)).accept(MediaType.APPLICATION_JSON))
        .andReturn();
    assertEquals(HttpStatus.OK.value(), action.getResponse().getStatus());
    MenuCategory savedCategory =
        objectMapper.readValue(action.getResponse().getContentAsString(), MenuCategory.class);
    assertEquals(name, savedCategory.getName());
  }
}