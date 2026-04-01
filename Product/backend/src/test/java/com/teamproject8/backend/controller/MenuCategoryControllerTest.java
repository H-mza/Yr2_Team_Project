package com.teamproject8.backend.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.teamproject8.backend.dto.MenuCategoryDto;
import com.teamproject8.backend.mapper.MenuCategoryMapper;
import com.teamproject8.backend.models.MenuCategory;
import com.teamproject8.backend.repository.MenuCategoryRepository;
import com.teamproject8.backend.repository.MenuItemRepository;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@AutoConfigureMockMvc(addFilters = false)
@Transactional
@ActiveProfiles("test")
public class MenuCategoryControllerTest {

  @Autowired
  private MockMvc mockMvc;

  @Autowired
  private ObjectMapper objectMapper;

  @Autowired
  private MenuCategoryRepository menuCategoryRepository;
  @Autowired
  private MenuItemRepository menuItemRepository;

  @Autowired
  private MenuCategoryMapper menuCategoryMapper;

  private final String URL = "/api/menu-category";

  @Test
  void addMenuCategoryTest() throws Exception {
    String name = "Drinks";
    MenuCategory category = new MenuCategory();
    category.setName(name);
    MvcResult action = mockMvc
        .perform(MockMvcRequestBuilders.post(URL)
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(category)).accept(MediaType.APPLICATION_JSON))
        .andReturn();
    assertEquals(HttpStatus.OK.value(), action.getResponse().getStatus());
    MenuCategory savedCategory = menuCategoryMapper.toMenuCategory(
        objectMapper.readValue(action.getResponse().getContentAsString(), MenuCategoryDto.class));
    assertEquals(name, savedCategory.getName());
  }

  @Test
  void getMenuCategoriesTest() throws Exception {
    MenuCategory category1 = new MenuCategory();
    category1.setName("Entrees");
    category1 = menuCategoryRepository.save(category1);
    MenuCategory category2 = new MenuCategory();
    category2.setName("Desserts");
    category2 = menuCategoryRepository.save(category2);
    MvcResult action = mockMvc
        .perform(MockMvcRequestBuilders.get(URL).accept(MediaType.APPLICATION_JSON))
        .andReturn();
    assertEquals(HttpStatus.OK.value(), action.getResponse().getStatus());
    List<MenuCategory> categories =
        objectMapper.readValue(action.getResponse().getContentAsString(),
            new tools.jackson.core.type.TypeReference<List<MenuCategory>>() {
            });

    List<MenuCategoryDto> menuCategoryDtos =
        objectMapper.readValue(action.getResponse().getContentAsString(), new TypeReference<>() {
        });
    List<MenuCategory> menuCategories = menuCategoryDtos.
            stream().
            map(menuCategoryMapper::toMenuCategory)
        .toList();

    assertEquals(2, categories.size());
    assertEquals(category1.getId(), categories.get(0).getId());
    assertEquals(category1.getName(), categories.get(0).getName());
    assertEquals(category2.getId(), categories.get(1).getId());
    assertEquals(category2.getName(), categories.get(1).getName());
  }

  @Test
  void getMenuCategoryTest() throws Exception {
    MenuCategory category1 = new MenuCategory();
    category1.setName("Entrees");
    category1 = menuCategoryRepository.save(category1);
    MvcResult action = mockMvc
        .perform(MockMvcRequestBuilders.get(URL + "/" + category1.getId())
            .accept(MediaType.APPLICATION_JSON))
        .andReturn();
    assertEquals(HttpStatus.OK.value(), action.getResponse().getStatus());
    MenuCategory menuCategory =
        objectMapper.readValue(action.getResponse().getContentAsString(), MenuCategory.class);

    assertEquals(category1.getId(), menuCategory.getId());
    assertEquals(category1.getName(), menuCategory.getName());
    assertEquals(category1.getDisplayOrder(), menuCategory.getDisplayOrder());
  }

  @Test
  void updateMenuCategoryTest() throws Exception {
    MenuCategory category = new MenuCategory();
    category.setName("Old Name");
    category = menuCategoryRepository.save(category);
    category.setName("New Name");
    MvcResult action = mockMvc
        .perform(MockMvcRequestBuilders.put(URL + "/" + category.getId())
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(category)).accept(MediaType.APPLICATION_JSON))
        .andReturn();
    assertEquals(HttpStatus.OK.value(), action.getResponse().getStatus());
    MenuCategory updatedCategory = menuCategoryMapper.toMenuCategory(
        objectMapper.readValue(action.getResponse().getContentAsString(), MenuCategoryDto.class));
    assertEquals(category.getId(), updatedCategory.getId());
    assertEquals("New Name", updatedCategory.getName());
  }

  @Test
  void deleteMenuCategoryTest() throws Exception {
    MenuCategory category = new MenuCategory();
    category.setName("To Be Deleted");
    category = menuCategoryRepository.save(category);
    Long id = category.getId();
    mockMvc.perform(MockMvcRequestBuilders.delete(URL + "/" + id)).andReturn();
    assertThrows(RuntimeException.class, () -> menuCategoryRepository.findById(id).orElseThrow());
  }
}
