package com.teamproject8.backend.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.teamproject8.backend.models.Alert;
import com.teamproject8.backend.models.enums.AlertStatus;
import com.teamproject8.backend.repository.AlertRepository;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
class AlertControllerTest {

  @Autowired
  private MockMvc mockMvc;

  @Autowired
  private AlertRepository alertRepository;

  @Autowired
  private ObjectMapper objectMapper;

  @BeforeEach
  void setup() {
    alertRepository.deleteAll();
  }

  // checks POST /alerts creates a new alert and returns it with OPEN status
  @Test
  void createAlertTest() throws Exception {

    Alert alert = new Alert();
    alert.setTableNumber(5);
    alert.setDescription("Need water");

    MvcResult action = mockMvc
        .perform(post("/alerts").contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(alert)))
        .andExpect(status().isCreated()).andReturn();

    Alert response = objectMapper.readValue(action.getResponse().getContentAsString(), Alert.class);

    assertEquals(5, response.getTableNumber());
    assertEquals("Need water", response.getDescription());
    assertEquals(AlertStatus.OPEN, response.getStatus());
  }
}