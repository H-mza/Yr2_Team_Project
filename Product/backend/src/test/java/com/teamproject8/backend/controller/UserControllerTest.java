package com.teamproject8.backend.controller;

import com.teamproject8.backend.models.AuthRequest;
import com.teamproject8.backend.models.Customer;
import com.teamproject8.backend.models.MenuItem;
import com.teamproject8.backend.repository.UserInfoRepository;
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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * Unit tests for UserController.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@AutoConfigureMockMvc
public class UserControllerTest {

  @Autowired
  private MockMvc mockMvc;
  @Autowired
  private ObjectMapper objectMapper;

  @Autowired
  private UserInfoRepository userInfoRepository;

  @BeforeEach
  void beforeEach() {
    userInfoRepository.deleteAll();
  }

  @Test
  void registerCustomerTest() throws Exception {
    Customer customer = new Customer();
    customer.setName("Kevin");
    customer.setEmail("kevin@example.com");
    customer.setPassword("password123");

    MvcResult action = mockMvc.perform(
            MockMvcRequestBuilders.post("/auth/register").contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(customer)).accept(MediaType.APPLICATION_JSON))
        .andReturn();

    assertEquals(HttpStatus.CREATED.value(), action.getResponse().getStatus());
  }

  @Test
  void loginUserTest() throws Exception {
    registerCustomerTest();

    AuthRequest authRequest = new AuthRequest();
    authRequest.setUsername("kevin@example.com");
    authRequest.setPassword("password123");

    MvcResult action = mockMvc.perform(
            MockMvcRequestBuilders.post("/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(authRequest)).accept(MediaType.APPLICATION_JSON))
        .andReturn();

    assertEquals(HttpStatus.OK.value(), action.getResponse().getStatus());

    String token = objectMapper.readValue(action.getResponse().getContentAsString(), String.class);
    assertNotNull(token);
  }
}
