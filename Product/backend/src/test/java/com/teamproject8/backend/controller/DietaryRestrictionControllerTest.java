package com.teamproject8.backend.controller;

import com.teamproject8.backend.models.DietaryRestriction;
import com.teamproject8.backend.repository.DietaryRestrictionRepository;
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

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Unit tests for DietaryRestrictionController.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@AutoConfigureMockMvc
public class DietaryRestrictionControllerTest {

  @Autowired
  private MockMvc mockMvc;
  @Autowired
  private ObjectMapper objectMapper;

  @Autowired
  private DietaryRestrictionRepository dietaryRestrictionRepository;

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

    dietaryRestriction =
        objectMapper.readValue(action.getResponse().getContentAsString(), DietaryRestriction.class);

    assertEquals(name, dietaryRestriction.getName());
  }
}
