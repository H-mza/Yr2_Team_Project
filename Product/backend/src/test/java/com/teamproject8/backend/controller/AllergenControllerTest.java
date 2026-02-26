package com.teamproject8.backend.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import com.teamproject8.backend.models.Allergen;
import com.teamproject8.backend.repository.AllergenRepository;
import tools.jackson.databind.ObjectMapper;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
class AllergenControllerTest {

  @Autowired
  private MockMvc mockMvc;

  @Autowired
  private AllergenRepository allergenRepository;

  @Autowired
  private ObjectMapper objectMapper;

  private List<Allergen> storedAllergens;

  @BeforeEach
  void setup() {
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
        .perform(post("/allergen").contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(allergen)))
        .andExpect(status().isOk())
        .andReturn();

    Allergen response =
        objectMapper.readValue(action.getResponse().getContentAsString(), Allergen.class);

    assertEquals("Dairy", response.getName());
  }

  @Test
  void updateAllergenTest() throws Exception {
    Allergen existing = storedAllergens.getFirst();
    existing.setName("UpdatedAllergen");

    MvcResult action = mockMvc
        .perform(put("/allergen/" + existing.getId()).contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(existing)))
        .andExpect(status().isOk())
        .andReturn();

    Allergen response =
        objectMapper.readValue(action.getResponse().getContentAsString(), Allergen.class);

    assertEquals("UpdatedAllergen", response.getName());
  }

  @Test
  void deleteAllergenTest() throws Exception {
    Allergen existing = storedAllergens.getFirst();
    Long id = existing.getId();

    mockMvc.perform(delete("/allergen/" + id)).andExpect(status().isNoContent());

    assertTrue(allergenRepository.findById(id).isEmpty());
  }
}
