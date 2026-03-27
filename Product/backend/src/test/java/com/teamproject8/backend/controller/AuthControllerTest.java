package com.teamproject8.backend.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.teamproject8.backend.dto.CustomerDto;
import com.teamproject8.backend.dto.LoginResponseDto;
import com.teamproject8.backend.dto.StaffDto;
import com.teamproject8.backend.dto.UserInfoDto;
import com.teamproject8.backend.dto.request.RegisterRequest;
import com.teamproject8.backend.models.AdminStaff;
import com.teamproject8.backend.models.AuthRequest;
import com.teamproject8.backend.models.Customer;
import com.teamproject8.backend.models.KitchenStaff;
import com.teamproject8.backend.models.UserInfo;
import com.teamproject8.backend.models.WaiterStaff;
import com.teamproject8.backend.repository.UserInfoRepository;
import java.util.Optional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

/**
 * Unit tests for UserController.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@AutoConfigureMockMvc(addFilters = false)
@Transactional
@ActiveProfiles("test")
public class AuthControllerTest {

  @Autowired
  private MockMvc mockMvc;
  @Autowired
  private ObjectMapper objectMapper;

  @Autowired
  private UserInfoRepository userInfoRepository;
  @Autowired
  private PasswordEncoder passwordEncoder;

  @Test
  void registerCustomerTest() throws Exception {
    RegisterRequest customer = new RegisterRequest();
    customer.setName("Kevin");
    customer.setEmail("kevin@example.com");
    customer.setPassword("Password123");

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

    Optional<UserInfo> saved = userInfoRepository.findByEmail("kevin@example.com");
    assertFalse(saved.isEmpty());

    UserInfo user = saved.get();
    assertEquals("ROLE_CUSTOMER", user.getRoles());
    assertTrue(passwordEncoder.matches("Password123", user.getPassword()));
  }

  @Test
  void registerWaiterTest() throws Exception {
    RegisterRequest waiter = new RegisterRequest();
    waiter.setName("Kevin");
    waiter.setEmail("waiter@example.com");
    waiter.setPassword("Password123");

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

    Optional<UserInfo> saved = userInfoRepository.findByEmail("waiter@example.com");
    assertFalse(saved.isEmpty());

    UserInfo user = saved.get();
    assertEquals("ROLE_WAITER", user.getRoles());
    assertTrue(passwordEncoder.matches("Password123", user.getPassword()));
  }

  @Test
  void registerKitchenTest() throws Exception {
    RegisterRequest kitchen = new RegisterRequest();
    kitchen.setName("Kevin");
    kitchen.setEmail("kitchen@example.com");
    kitchen.setPassword("Password123");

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

    Optional<UserInfo> saved = userInfoRepository.findByEmail("kitchen@example.com");
    assertFalse(saved.isEmpty());

    UserInfo user = saved.get();
    assertEquals("ROLE_KITCHEN", user.getRoles());
    assertTrue(passwordEncoder.matches("Password123", user.getPassword()));
  }

  @Test
  void registerAdminTest() throws Exception {
    RegisterRequest admin = new RegisterRequest();
    admin.setName("Kevin");
    admin.setEmail("admin@example.com");
    admin.setPassword("Password123");

    MvcResult action = mockMvc.perform(
            MockMvcRequestBuilders
                .post("/auth/register/staff/admin")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(admin))
                .accept(MediaType.APPLICATION_JSON))
        .andReturn();

    assertEquals(HttpStatus.OK.value(), action.getResponse().getStatus());

    StaffDto staffDto = objectMapper.readValue(
        action.getResponse().getContentAsString(), StaffDto.class);
    assertEquals(admin.getName(), staffDto.getName());
    assertEquals(admin.getEmail(), staffDto.getEmail());

    Optional<UserInfo> saved = userInfoRepository.findByEmail("admin@example.com");
    assertFalse(saved.isEmpty());

    UserInfo user = saved.get();
    assertEquals("ROLE_ADMIN", user.getRoles());
    assertTrue(passwordEncoder.matches("Password123", user.getPassword()));
  }

  @Test
  void loginUserTest() throws Exception {

    // Register customer before logging in.
    RegisterRequest customer = new RegisterRequest();
    customer.setName("Kevin");
    customer.setEmail("kevin@example.com");
    customer.setPassword("Password123");

    mockMvc.perform(
        MockMvcRequestBuilders.post("/auth/register/customer")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(customer))
    );

    AuthRequest authRequest = new AuthRequest();
    authRequest.setUsername("kevin@example.com");
    authRequest.setPassword("Password123");

    MvcResult action = mockMvc.perform(
            MockMvcRequestBuilders.post("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(authRequest))
                .accept(MediaType.APPLICATION_JSON))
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
