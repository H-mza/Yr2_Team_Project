package com.teamproject8.backend.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;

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

import com.teamproject8.backend.models.Customer;
import com.teamproject8.backend.repository.UserInfoRepository;

import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

/**
 * Tests for registration input validation.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@AutoConfigureMockMvc(addFilters = false)
@Transactional
@ActiveProfiles("test")
public class UserValidationTest {

  @Autowired
  private MockMvc mockMvc;
  @Autowired
  private ObjectMapper objectMapper;
  @Autowired
  private UserInfoRepository userInfoRepository;

  private final String URL = "/api/auth";

  @Test
  void rejectBlankName() throws Exception {
    Customer customer = new Customer();
    customer.setName("");
    customer.setEmail("test@example.com");
    customer.setPassword("Password123");

    MvcResult result = performRegister(customer);
    assertEquals(HttpStatus.BAD_REQUEST.value(), result.getResponse().getStatus());
  }

  @Test
  void rejectInvalidEmail() throws Exception {
    Customer customer = new Customer();
    customer.setName("Kevin");
    customer.setEmail("not-an-email");
    customer.setPassword("Password123");

    MvcResult result = performRegister(customer);
    assertEquals(HttpStatus.BAD_REQUEST.value(), result.getResponse().getStatus());
  }

  @Test
  void rejectWeakPassword() throws Exception {
    Customer customer = new Customer();
    customer.setName("Kevin");
    customer.setEmail("test@example.com");
    customer.setPassword("weak");

    MvcResult result = performRegister(customer);
    assertEquals(HttpStatus.BAD_REQUEST.value(), result.getResponse().getStatus());
  }

  @Test
  void rejectPasswordWithoutUppercase() throws Exception {
    Customer customer = new Customer();
    customer.setName("Kevin");
    customer.setEmail("test@example.com");
    customer.setPassword("password123");

    MvcResult result = performRegister(customer);
    assertEquals(HttpStatus.BAD_REQUEST.value(), result.getResponse().getStatus());
  }

  @Test
  void rejectDuplicateEmail() throws Exception {
    Customer first = new Customer();
    first.setName("Kevin");
    first.setEmail("duplicate@example.com");
    first.setPassword("Password123");
    performRegister(first);

    Customer second = new Customer();
    second.setName("Other");
    second.setEmail("duplicate@example.com");
    second.setPassword("Password456");

    MvcResult result = performRegister(second);
    assertEquals(HttpStatus.CONFLICT.value(), result.getResponse().getStatus());
  }

  private MvcResult performRegister(Customer customer) throws Exception {
    return mockMvc.perform(
        MockMvcRequestBuilders.post(URL + "/register/customer")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(customer))
            .accept(MediaType.APPLICATION_JSON))
        .andReturn();
  }
}
