package com.teamproject8.backend.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.ArrayList;
import java.util.List;
import com.teamproject8.backend.dto.AllergenDto;
import com.teamproject8.backend.mapper.AllergenMapper;
import com.teamproject8.backend.models.Allergen;
import com.teamproject8.backend.repository.AllergenRepository;
import com.teamproject8.backend.repository.MenuItemRepository;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
@Transactional
@ActiveProfiles("test")
class AllergenControllerTest {

  @Autowired
  private MockMvc mockMvc;

  @Autowired
  private AllergenRepository allergenRepository;

  @Autowired
  private ObjectMapper objectMapper;

  @Autowired
  private AllergenMapper allergenMapper;

  private List<Allergen> storedAllergens;

  private final String URL = "/api/allergen";

  @BeforeEach
  void setup() {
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
        .perform(post(URL).contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(allergen)))
        .andExpect(status().isOk())
        .andReturn();

    Allergen response = allergenMapper.toAllergen(
        objectMapper.readValue(action.getResponse().getContentAsString(), AllergenDto.class));

    assertEquals("Dairy", response.getName());
  }

  @Test
  void getAllergensTest() throws Exception {

    MvcResult action = mockMvc.perform(
        MockMvcRequestBuilders.get(URL).contentType(MediaType.APPLICATION_JSON)
            .accept(MediaType.APPLICATION_JSON)).andReturn();

    List<AllergenDto> allergenDtos =
        objectMapper.readValue(action.getResponse().getContentAsString(), new TypeReference<>() {
        });
    List<Allergen> allergens = allergenDtos.
        stream().
        map(allergenMapper::toAllergen)
        .toList();

    assertEquals(storedAllergens.size(), allergens.size());

    for (int i = 0; i < allergens.size(); i++) {
      assertEquals(storedAllergens.get(i).getId(), allergens.get(i).getId());
      assertEquals(storedAllergens.get(i).getName(),
          allergens.get(i).getName());
    }
  }

  @Test
  void updateAllergenTest() throws Exception {
    Allergen existing = storedAllergens.getFirst();
    existing.setName("UpdatedAllergen");

    MvcResult action = mockMvc
        .perform(put(URL + "/" + existing.getId()).contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(existing)))
        .andExpect(status().isOk())
        .andReturn();

    Allergen response = allergenMapper.toAllergen(
        objectMapper.readValue(action.getResponse().getContentAsString(), AllergenDto.class));

    assertEquals("UpdatedAllergen", response.getName());
  }

  @Test
  void deleteAllergenTest() throws Exception {
    Allergen existing = storedAllergens.getFirst();
    Long id = existing.getId();

    mockMvc.perform(delete(URL + "/" + id)).andExpect(status().isNoContent());

    assertTrue(allergenRepository.findById(id).isEmpty());
  }
}
