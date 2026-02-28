package com.teamproject8.backend.controller;

import com.teamproject8.backend.dto.CustomerDto;
import com.teamproject8.backend.dto.LoginResponseDto;
import com.teamproject8.backend.dto.StaffDto;
import com.teamproject8.backend.dto.UserInfoDto;
import com.teamproject8.backend.mapper.UserInfoMapper;
import com.teamproject8.backend.models.AuthRequest;
import com.teamproject8.backend.models.Customer;
import com.teamproject8.backend.models.KitchenStaff;
import com.teamproject8.backend.models.UserInfo;
import com.teamproject8.backend.models.WaiterStaff;
import com.teamproject8.backend.repository.UserInfoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import tools.jackson.databind.ObjectMapper;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for UserController.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@AutoConfigureMockMvc(addFilters = false)
public class UserControllerTest {

  @Autowired
  private MockMvc mockMvc;
  @Autowired
  private ObjectMapper objectMapper;

  @Autowired
  private UserInfoRepository userInfoRepository;

  @Autowired
  private PasswordEncoder passwordEncoder;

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
            MockMvcRequestBuilders
                .post("/auth/register/customer")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(customer))
                .accept(MediaType.APPLICATION_JSON))
        .andReturn();

    assertEquals(HttpStatus.OK.value(), action.getResponse().getStatus());

    CustomerDto customerDto = objectMapper.readValue(
        action.getResponse().getContentAsString(), CustomerDto.class);
    assertEquals(customer.getName(), customerDto.getName());
    assertEquals(customer.getEmail(), customerDto.getEmail());

    Optional<UserInfo> savedCustomer = userInfoRepository.findByEmail("kevin@example.com");
    assertFalse(savedCustomer.isEmpty());
    assertTrue(passwordEncoder.matches("password123", savedCustomer.get().getPassword()));
  }

  @Test
  void registerWaiterTest() throws Exception {
    WaiterStaff waiter = new WaiterStaff();
    waiter.setName("Kevin");
    waiter.setEmail("waiter@example.com");
    waiter.setPassword("password123");

    MvcResult action = mockMvc.perform(
            MockMvcRequestBuilders
                .post("/auth/register/staff/waiter")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(waiter))
                .accept(MediaType.APPLICATION_JSON))
        .andReturn();

    assertEquals(HttpStatus.OK.value(), action.getResponse().getStatus());

    StaffDto staffDto = objectMapper.readValue(
        action.getResponse().getContentAsString(), StaffDto.class);
    assertEquals(waiter.getName(), staffDto.getName());
    assertEquals(waiter.getEmail(), staffDto.getEmail());

    Optional<UserInfo> savedCustomer = userInfoRepository.findByEmail("waiter@example.com");
    assertFalse(savedCustomer.isEmpty());
    assertTrue(passwordEncoder.matches("password123", savedCustomer.get().getPassword()));
  }

  @Test
  void registerKitchenTest() throws Exception {
    KitchenStaff kitchen = new KitchenStaff();
    kitchen.setName("Kevin");
    kitchen.setEmail("kitchen@example.com");
    kitchen.setPassword("password123");

    MvcResult action = mockMvc.perform(
            MockMvcRequestBuilders
                .post("/auth/register/staff/kitchen")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(kitchen))
                .accept(MediaType.APPLICATION_JSON))
        .andReturn();

    assertEquals(HttpStatus.OK.value(), action.getResponse().getStatus());

    StaffDto staffDto = objectMapper.readValue(
        action.getResponse().getContentAsString(), StaffDto.class);
    assertEquals(kitchen.getName(), staffDto.getName());
    assertEquals(kitchen.getEmail(), staffDto.getEmail());

    Optional<UserInfo> savedCustomer = userInfoRepository.findByEmail("kitchen@example.com");
    assertFalse(savedCustomer.isEmpty());
    assertTrue(passwordEncoder.matches("password123", savedCustomer.get().getPassword()));
  }

  @Test
  void loginUserTest() throws Exception {

    // Register customer before logging in.
    UserInfo customer = new UserInfo();
    customer.setName("Kevin");
    customer.setEmail("kevin@example.com");
    customer.setPassword("password123");

    mockMvc.perform(
        MockMvcRequestBuilders.post("/auth/register/customer")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(customer))
    );

    AuthRequest authRequest = new AuthRequest();
    authRequest.setUsername("kevin@example.com");
    authRequest.setPassword("password123");

    MvcResult action = mockMvc.perform(
            MockMvcRequestBuilders.post("/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(authRequest)).accept(MediaType.APPLICATION_JSON))
        .andReturn();

    assertEquals(HttpStatus.OK.value(), action.getResponse().getStatus());

    LoginResponseDto loginResponseDto = objectMapper.readValue(
        action.getResponse().getContentAsString(), LoginResponseDto.class);

    UserInfoDto userInfoDto = loginResponseDto.getUserInfoDto();
    assertEquals(customer.getName(), userInfoDto.getName());
    assertEquals(customer.getEmail(), userInfoDto.getEmail());

    String token = loginResponseDto.getToken();
    assertNotNull(token);
  }
}
