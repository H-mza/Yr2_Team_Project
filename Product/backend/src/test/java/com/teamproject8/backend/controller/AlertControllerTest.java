package com.teamproject8.backend.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import com.teamproject8.backend.models.Alert;
import com.teamproject8.backend.models.AlertRequest;
import com.teamproject8.backend.repository.AlertRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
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
import tools.jackson.databind.ObjectMapper;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@AutoConfigureMockMvc(addFilters = false)
@Transactional
@ActiveProfiles("test")
public class AlertControllerTest {

  @Autowired
  private MockMvc mockMvc;

  @Autowired
  private ObjectMapper objectMapper;

  @Autowired
  private AlertRepository alertRepository;

  private Alert alert;

  @BeforeEach
  void beforeEach() {
    alert = new Alert();
    alert.setTableNumber(1);
    alert.setDescription("Test alert");
    alert = alertRepository.save(alert);
  }

  // checks POST /alerts returns CREATED and correct table number
  @Test
  void createAlertTest() throws Exception {

    AlertRequest request = new AlertRequest();;
    request.setTableNumber(5);
    request.setDescription("Need water");

    MvcResult action = mockMvc.perform(post("/alerts").contentType(MediaType.APPLICATION_JSON)
        .content(objectMapper.writeValueAsString(request))).andReturn();
    assertEquals(HttpStatus.CREATED.value(), action.getResponse().getStatus());

    Alert response = objectMapper.readValue(action.getResponse().getContentAsString(), Alert.class);

    assertEquals(5, response.getTableNumber());
    assertEquals("Need water", response.getDescription());
  }

  // checks GET /alerts/open returns stored alerts
  @Test
  void getOpenAlertsTest() throws Exception {

    Alert alert = new Alert();
    alert.setTableNumber(9);
    alert.setDescription("I would like to put in a new order");
    alertRepository.save(alert);
    MvcResult action = mockMvc
        .perform(MockMvcRequestBuilders.get("/alerts/open").contentType(MediaType.APPLICATION_JSON))
        .andReturn();
    assertEquals(HttpStatus.OK.value(), action.getResponse().getStatus());
  }

  // checks PUT /alerts/{id}/resolve returns OK
  @Test
  void resolveAlertTest() throws Exception {

    Alert alert = new Alert();
    alert.setTableNumber(1);
    alert.setDescription("I split ketchup can I get tissues please");
    alert = alertRepository.save(alert);
    MvcResult action = mockMvc
        .perform(MockMvcRequestBuilders.put("/alerts/" + alert.getId() + "/resolve")).andReturn();
    assertEquals(HttpStatus.OK.value(), action.getResponse().getStatus());
  }

  // checks resolving non existing alert throws exception
  @Test
  void resolveInvalidAlertTest() throws Exception {

    MvcResult action = mockMvc.perform(
        MockMvcRequestBuilders.put("/alerts/999/resolve")
    ).andReturn();

    assertEquals(HttpStatus.NOT_FOUND.value(), action.getResponse().getStatus());
  }

  // Endpoint updates alert
  @Test
  void notifyOthers_success() throws Exception {
    Alert alert = new Alert();
    alert.setTableNumber(1);
    alertRepository.save(alert);
    MvcResult result =
        mockMvc.perform(MockMvcRequestBuilders.put("/alerts/" + alert.getId() + "/notifyOthers")
            .contentType(MediaType.APPLICATION_JSON)).andReturn();
    assertEquals(HttpStatus.OK.value(), result.getResponse().getStatus());
  }

  // Returns 404 for invalid id
  @Test
  void notifyOthers_notFound() throws Exception {

    MvcResult result = mockMvc.perform(MockMvcRequestBuilders.put("/alerts/999/notifyOthers")
        .contentType(MediaType.APPLICATION_JSON)).andReturn();

    assertEquals(HttpStatus.NOT_FOUND.value(), result.getResponse().getStatus());
  }
}
