package com.teamproject8.backend.controller;

import com.teamproject8.backend.models.Allergen;
import com.teamproject8.backend.models.MenuItem;
import com.teamproject8.backend.repository.AllergenRepository;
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
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@AutoConfigureMockMvc
public class AllergenControllerTest {

  @Autowired
  private MockMvc mockMvc;

  @Autowired
  private ObjectMapper objectMapper;

  @Autowired
  private AllergenRepository allergenRepository;

  @Autowired
  private MenuItemRepository menuItemRepository;

  private List<Allergen> storedAllergens;

  @BeforeEach
  void beforeEach() {
    // Clear data before each test so IDs are auto-generated properly
    menuItemRepository.deleteAll();
    allergenRepository.deleteAll();

    storedAllergens = new ArrayList<>();

    Allergen allergen1 = new Allergen();
    allergen1.setName("Peanuts");
    allergen1 = allergenRepository.save(allergen1);
    storedAllergens.add(allergen1);

    Allergen allergen2 = new Allergen();
    allergen2.setName("Shellfish");
    allergen2 = allergenRepository.save(allergen2);
    storedAllergens.add(allergen2);
  }

  @Test
  void addAllergenTest() throws Exception {
    Allergen allergen = new Allergen();
    allergen.setName("Dairy");

    MvcResult action = mockMvc
        .perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
            .post("/allergen").contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(allergen)).accept(MediaType.APPLICATION_JSON))
        .andReturn();

    assertEquals(HttpStatus.OK.value(), action.getResponse().getStatus());

    Allergen response =
        objectMapper.readValue(action.getResponse().getContentAsString(), Allergen.class);
    assertEquals("Dairy", response.getName());
    assertNotNull(response.getId()); // ensure ID is generated
  }

  @Test
  void getAllergensTest() throws Exception {
    MvcResult action = mockMvc
        .perform(
            org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get("/allergen")
                .contentType(MediaType.APPLICATION_JSON).accept(MediaType.APPLICATION_JSON))
        .andReturn();

    List<Allergen> allergens =
        objectMapper.readValue(action.getResponse().getContentAsString(), new TypeReference<>() {});

    assertEquals(storedAllergens.size(), allergens.size());
    for (int i = 0; i < allergens.size(); i++) {
      assertEquals(storedAllergens.get(i).getId(), allergens.get(i).getId());
      assertEquals(storedAllergens.get(i).getName(), allergens.get(i).getName());
    }
  }

  @Test
  void updateAllergenTest() throws Exception {
    Allergen existing = storedAllergens.get(0);
    existing.setName("UpdatedAllergen");

    MvcResult action = mockMvc
        .perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
            .put("/allergen/" + existing.getId()).contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(existing)).accept(MediaType.APPLICATION_JSON))
        .andReturn();

    assertEquals(HttpStatus.OK.value(), action.getResponse().getStatus());

    Allergen response =
        objectMapper.readValue(action.getResponse().getContentAsString(), Allergen.class);
    assertEquals(existing.getId(), response.getId());
    assertEquals("UpdatedAllergen", response.getName());
    }

  @Test
  void deleteAllergenTest() throws Exception {
    Allergen existing = storedAllergens.get(0);
    Long id = existing.getId();

    mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
        .delete("/allergen/" + id)).andReturn();

    assertThrows(RuntimeException.class, () -> allergenRepository.findById(id).orElseThrow());
  }

  @Test
  void addMenuItemAllergenRelationTest() throws Exception {
    MenuItem menuItem = new MenuItem();
    menuItem.setName("Burger");
    menuItem = menuItemRepository.save(menuItem);

    Allergen allergen = storedAllergens.get(0);

    MvcResult action =
        mockMvc
            .perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                .post("/menu-item/" + menuItem.getId() + "/allergen/" + allergen.getId()))
            .andReturn();

    assertEquals(HttpStatus.OK.value(), action.getResponse().getStatus());
  }

  @Test
  void deleteMenuItemAllergenRelationTest() throws Exception {
    MenuItem menuItem = new MenuItem();
    menuItem.setName("Pizza");
    menuItem = menuItemRepository.save(menuItem);

    Allergen allergen = storedAllergens.get(0);

    // First add the relation
    mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
        .post("/menu-item/" + menuItem.getId() + "/allergen/" + allergen.getId())).andReturn();

    // Then delete it
    MvcResult action = mockMvc
        .perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
            .delete("/menu-item/" + menuItem.getId() + "/allergen/" + allergen.getId()))
        .andReturn();

    assertEquals(HttpStatus.OK.value(), action.getResponse().getStatus());
  }
}
