package com.teamproject8.backend.controller;

import com.teamproject8.backend.dto.DietaryRestrictionDto;
import com.teamproject8.backend.mapper.DietaryRestrictionMapper;
import com.teamproject8.backend.models.DietaryRestriction;
import com.teamproject8.backend.repository.DietaryRestrictionRepository;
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
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Unit tests for DietaryRestrictionController.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@AutoConfigureMockMvc(addFilters = false)
public class DietaryRestrictionControllerTest {

  @Autowired
  private MockMvc mockMvc;
  @Autowired
  private ObjectMapper objectMapper;

  @Autowired
  private DietaryRestrictionRepository dietaryRestrictionRepository;
  @Autowired
  private MenuItemRepository menuItemRepository;

  @Autowired
  private MenuItemRepository menuItemRepository;

  @Autowired
  private DietaryRestrictionMapper dietaryRestrictionMapper;

  private List<DietaryRestriction> storedDietaryRestrictions;

  @BeforeEach
  void beforeEach() {
    menuItemRepository.deleteAll();
    dietaryRestrictionRepository.deleteAll();

    storedDietaryRestrictions = new ArrayList<>();

    DietaryRestriction dietaryRestriction1 = new DietaryRestriction();
    dietaryRestriction1.setName("Gluten");
    dietaryRestriction1 = dietaryRestrictionRepository.save(dietaryRestriction1);
    storedDietaryRestrictions.add(dietaryRestriction1);

    DietaryRestriction dietaryRestriction2 = new DietaryRestriction();
    dietaryRestriction2.setName("Dairy");
    dietaryRestriction2 = dietaryRestrictionRepository.save(dietaryRestriction2);
    storedDietaryRestrictions.add(dietaryRestriction2);

    DietaryRestriction dietaryRestriction3 = new DietaryRestriction();
    dietaryRestriction3.setName("Vegan");
    dietaryRestriction3 = dietaryRestrictionRepository.save(dietaryRestriction3);
    storedDietaryRestrictions.add(dietaryRestriction3);
  }

  @Test
  void addDietaryRestrictionTest() throws Exception {

    String name = "Gluten";

    DietaryRestriction dietaryRestriction = new DietaryRestriction();
    dietaryRestriction.setName(name);

    MvcResult action = mockMvc.perform(
        MockMvcRequestBuilders.post("/dietary-restriction").contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(dietaryRestriction))
            .accept(MediaType.APPLICATION_JSON)).andReturn();

    assertEquals(HttpStatus.OK.value(), action.getResponse().getStatus());

    dietaryRestriction = dietaryRestrictionMapper.toDietaryRestriction(
        objectMapper.readValue(action.getResponse().getContentAsString(), DietaryRestrictionDto.class));

    assertEquals(name, dietaryRestriction.getName());
  }

  @Test
  void getDietaryRestrictionsTest() throws Exception {

    MvcResult action = mockMvc.perform(
        MockMvcRequestBuilders.get("/dietary-restriction").contentType(MediaType.APPLICATION_JSON)
            .accept(MediaType.APPLICATION_JSON)).andReturn();

    List<DietaryRestrictionDto> dietaryRestrictionDtos =
        objectMapper.readValue(action.getResponse().getContentAsString(), new TypeReference<>() {
        });
    List<DietaryRestriction> dietaryRestrictions = dietaryRestrictionDtos.
        stream().
        map(dietaryRestrictionMapper::toDietaryRestriction)
        .toList();

    assertEquals(storedDietaryRestrictions.size(), dietaryRestrictions.size());

    for (int i = 0; i < dietaryRestrictions.size(); i++) {
      assertEquals(storedDietaryRestrictions.get(i).getId(), dietaryRestrictions.get(i).getId());
      assertEquals(storedDietaryRestrictions.get(i).getName(),
          dietaryRestrictions.get(i).getName());
    }
  }

  @Test
  void updateDietaryRestrictionTest() throws Exception {

    String newName = "NewDietaryRestrictionName";

    DietaryRestriction existingDietaryRestriction = storedDietaryRestrictions.getFirst();
    existingDietaryRestriction.setName(newName);

    MvcResult action = mockMvc.perform(
        MockMvcRequestBuilders.put("/dietary-restriction/" + existingDietaryRestriction.getId())
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(existingDietaryRestriction))
            .accept(MediaType.APPLICATION_JSON)).andReturn();

    assertEquals(HttpStatus.OK.value(), action.getResponse().getStatus());

    DietaryRestriction dietaryRestriction = dietaryRestrictionMapper.toDietaryRestriction(
        objectMapper.readValue(action.getResponse().getContentAsString(), DietaryRestrictionDto.class));

    assertEquals(existingDietaryRestriction.getId(), dietaryRestriction.getId());
    assertEquals(newName, dietaryRestriction.getName());
  }

  @Test
  void deleteDietaryRestrictionTest() throws Exception {

    DietaryRestriction existingDietaryRestriction = storedDietaryRestrictions.getFirst();
    Long id = existingDietaryRestriction.getId();

    mockMvc.perform(MockMvcRequestBuilders.delete("/dietary-restriction/" + id)).andReturn();

    assertThrows(RuntimeException.class,
        () -> dietaryRestrictionRepository.findById(id).orElseThrow());
  }
}
