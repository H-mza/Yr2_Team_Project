package com.teamproject8.backend.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import com.teamproject8.backend.models.Alert;
import com.teamproject8.backend.repository.AlertRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import tools.jackson.databind.ObjectMapper;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@AutoConfigureMockMvc(addFilters = false)
public class AlertControllerTest {

  @Autowired
  private MockMvc mockMvc;

  @Autowired
  private ObjectMapper objectMapper;

  @Autowired
  private AlertRepository alertRepository;

  @BeforeEach
  void beforeEach() {
    alertRepository.deleteAll();
  }

  // checks POST /alerts returns CREATED and correct table number
  @Test
  void createAlertTest() throws Exception {

    Alert alert = new Alert();
    alert.setTableNumber(5);
    alert.setDescription("Need water");

    MvcResult action = mockMvc.perform(post("/alerts").contentType(MediaType.APPLICATION_JSON)
        .content(objectMapper.writeValueAsString(alert))).andReturn();

    assertEquals(HttpStatus.CREATED.value(), action.getResponse().getStatus());

    Alert response = objectMapper.readValue(action.getResponse().getContentAsString(), Alert.class);

    assertEquals(5, response.getTableNumber());
  }
}