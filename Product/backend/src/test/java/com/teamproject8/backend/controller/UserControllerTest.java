package com.teamproject8.backend.controller;

import com.teamproject8.backend.dto.request.UpdatePasswordRequest;
import com.teamproject8.backend.dto.request.UpdateProfileRequest;
import com.teamproject8.backend.factory.UserFactory;
import com.teamproject8.backend.mapper.UserInfoMapper;
import com.teamproject8.backend.models.AdminStaff;
import com.teamproject8.backend.models.Customer;
import com.teamproject8.backend.models.WaiterStaff;
import com.teamproject8.backend.repository.UserInfoRepository;
import com.teamproject8.backend.service.JwtService;
import com.teamproject8.backend.service.UserInfoService;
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

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for UserController.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@AutoConfigureMockMvc()
@Transactional
@ActiveProfiles("test")
public class UserControllerTest {

  @Autowired
  private MockMvc mockMvc;
  @Autowired
  private ObjectMapper objectMapper;

  @Autowired
  private UserInfoRepository userInfoRepository;

  @Autowired
  private UserInfoMapper userInfoMapper;
  @Autowired
  private UserFactory userFactory;
  @Autowired
  private UserInfoService userInfoService;

  @Autowired
  private PasswordEncoder passwordEncoder;
  @Autowired
  private JwtService jwtService;

  private Customer customer;
  private WaiterStaff waiter;
  private AdminStaff admin;

  private final String URL = "/api/user";

  @BeforeEach
  void beforeEach() {
    admin = userFactory.admin();
    admin.setName("Admin Name");
    admin.setEmail("admin@example.com");
    admin.setPassword("Password123");
    admin = userInfoService.addUser(admin);

    waiter = userFactory.waiter();
    waiter.setName("User Name");
    waiter.setEmail("user@example.com");
    waiter.setPassword("Password123");
    waiter = userInfoService.addUser(waiter);

    customer = userFactory.customer();
    customer.setName("Customer Name");
    customer.setEmail("customer@example.com");
    customer.setPassword("Password123");
    customer = userInfoService.addUser(customer);
  }

  @Test
  void deleteUser_NotAdmin_ReturnsForbidden() throws Exception {

    String token = jwtService.generateToken(waiter.getEmail());

    MvcResult action = mockMvc
        .perform(MockMvcRequestBuilders.delete(URL + "/" + waiter.getId())
            .header("Authorization", "Bearer " + token)
            .contentType(MediaType.APPLICATION_JSON)
            .accept(MediaType.APPLICATION_JSON))
        .andReturn();

    assertTrue(userInfoRepository.findByEmail(waiter.getEmail()).isPresent());

    assertEquals(HttpStatus.FORBIDDEN.value(), action.getResponse().getStatus());
  }

  @Test
  void listStaff_Admin_ReturnsOk() throws Exception {

    String token = jwtService.generateToken(admin.getEmail());

    MvcResult action = mockMvc
        .perform(MockMvcRequestBuilders.get(URL + "/staff")
            .header("Authorization", "Bearer " + token)
            .accept(MediaType.APPLICATION_JSON))
        .andReturn();

    assertEquals(HttpStatus.OK.value(), action.getResponse().getStatus());
    String body = action.getResponse().getContentAsString();
    assertTrue(body.contains(admin.getEmail()));
    assertTrue(body.contains(waiter.getEmail()));
  }

  @Test
  void listStaff_Waiter_ReturnsForbidden() throws Exception {

    String token = jwtService.generateToken(waiter.getEmail());

    MvcResult action = mockMvc
        .perform(MockMvcRequestBuilders.get(URL + "/staff")
            .header("Authorization", "Bearer " + token)
            .accept(MediaType.APPLICATION_JSON))
        .andReturn();

    assertEquals(HttpStatus.FORBIDDEN.value(), action.getResponse().getStatus());
  }

  @Test
  void staffSalesSummary_Admin_ReturnsOk() throws Exception {

    String token = jwtService.generateToken(admin.getEmail());

    MvcResult action = mockMvc
        .perform(MockMvcRequestBuilders.get(URL + "/staff/sales-summary")
            .header("Authorization", "Bearer " + token)
            .accept(MediaType.APPLICATION_JSON))
        .andReturn();

    assertEquals(HttpStatus.OK.value(), action.getResponse().getStatus());
    assertTrue(action.getResponse().getContentAsString().startsWith("["));
  }

  @Test
  void staffSalesSummary_Waiter_ReturnsForbidden() throws Exception {

    String token = jwtService.generateToken(waiter.getEmail());

    MvcResult action = mockMvc
        .perform(MockMvcRequestBuilders.get(URL + "/staff/sales-summary")
            .header("Authorization", "Bearer " + token)
            .accept(MediaType.APPLICATION_JSON))
        .andReturn();

    assertEquals(HttpStatus.FORBIDDEN.value(), action.getResponse().getStatus());
  }

  @Test
  void listCustomers_Admin_ReturnsOk() throws Exception {

    String token = jwtService.generateToken(admin.getEmail());

    MvcResult action = mockMvc
        .perform(MockMvcRequestBuilders.get(URL + "/customers")
            .header("Authorization", "Bearer " + token)
            .accept(MediaType.APPLICATION_JSON))
        .andReturn();

    assertEquals(HttpStatus.OK.value(), action.getResponse().getStatus());
    String body = action.getResponse().getContentAsString();
    assertTrue(body.contains(customer.getEmail()));
  }

  @Test
  void listCustomers_Waiter_ReturnsForbidden() throws Exception {

    String token = jwtService.generateToken(waiter.getEmail());

    MvcResult action = mockMvc
        .perform(MockMvcRequestBuilders.get(URL + "/customers")
            .header("Authorization", "Bearer " + token)
            .accept(MediaType.APPLICATION_JSON))
        .andReturn();

    assertEquals(HttpStatus.FORBIDDEN.value(), action.getResponse().getStatus());
  }

  @Test
  void deleteUser_Admin_ReturnsNoContent() throws Exception {

    String token = jwtService.generateToken(admin.getEmail());

    MvcResult action = mockMvc
        .perform(MockMvcRequestBuilders.delete(URL + "/" + waiter.getId())
            .header("Authorization", "Bearer " + token)
            .contentType(MediaType.APPLICATION_JSON)
            .accept(MediaType.APPLICATION_JSON))
        .andReturn();

    assertTrue(userInfoRepository.findByEmail(waiter.getEmail()).isEmpty());

    assertEquals(HttpStatus.NO_CONTENT.value(), action.getResponse().getStatus());
  }

  @Test
  void updatePassword_ValidPassword_ReturnsOk() throws Exception {

    UpdatePasswordRequest password = new UpdatePasswordRequest("NewPassword123456");

    String token = jwtService.generateToken(customer.getEmail());

    MvcResult action = mockMvc.perform(
            MockMvcRequestBuilders.post(URL + "/" + customer.getId() + "/password")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(password))
                .accept(MediaType.APPLICATION_JSON))
        .andReturn();

    assertEquals(HttpStatus.OK.value(), action.getResponse().getStatus());

    assertTrue(passwordEncoder.matches(password.getPassword(),
        userInfoRepository.findById(customer.getId()).get().getPassword()));
  }

  @Test
  void updatePassword_InvalidPassword_ReturnsOk() throws Exception {

    UpdatePasswordRequest password = new UpdatePasswordRequest("onlylowercase");

    String token = jwtService.generateToken(customer.getEmail());

    MvcResult action = mockMvc.perform(
            MockMvcRequestBuilders.post(URL + "/" + customer.getId() + "/password")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(password))
                .accept(MediaType.APPLICATION_JSON))
        .andReturn();

    assertEquals(HttpStatus.BAD_REQUEST.value(), action.getResponse().getStatus());
  }

  @Test
  void updatePassword_InvalidUser_ReturnsUnauthorized() throws Exception {

    UpdatePasswordRequest password = new UpdatePasswordRequest("NewPassword123456");

    String token = jwtService.generateToken(waiter.getEmail());

    MvcResult action = mockMvc.perform(
            MockMvcRequestBuilders.post(URL + "/" + customer.getId() + "/password")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(password))
                .accept(MediaType.APPLICATION_JSON))
        .andReturn();

    assertEquals(HttpStatus.UNAUTHORIZED.value(), action.getResponse().getStatus());
  }

  @Test
  void updatePassword_AdminUser_ReturnsOk() throws Exception {

    UpdatePasswordRequest password = new UpdatePasswordRequest("NewPassword123456");

    String token = jwtService.generateToken(admin.getEmail());

    MvcResult action = mockMvc.perform(
            MockMvcRequestBuilders.post(URL + "/" + customer.getId() + "/password")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(password))
                .accept(MediaType.APPLICATION_JSON))
        .andReturn();

    assertEquals(HttpStatus.OK.value(), action.getResponse().getStatus());

    assertTrue(passwordEncoder.matches(password.getPassword(),
        userInfoRepository.findById(customer.getId()).get().getPassword()));
  }

  @Test
  void updateProfile_AdminSelf_ReturnsOk() throws Exception {

    UpdateProfileRequest body = new UpdateProfileRequest("Renamed Admin");

    String token = jwtService.generateToken(admin.getEmail());

    MvcResult action = mockMvc.perform(
            MockMvcRequestBuilders.patch(URL + "/" + admin.getId() + "/profile")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(body))
                .accept(MediaType.APPLICATION_JSON))
        .andReturn();

    assertEquals(HttpStatus.OK.value(), action.getResponse().getStatus());
    assertEquals("Renamed Admin",
        userInfoRepository.findById(admin.getId()).get().getName());
  }

  @Test
  void updateProfile_WaiterOtherUser_ReturnsForbidden() throws Exception {

    UpdateProfileRequest body = new UpdateProfileRequest("Not Allowed");

    String token = jwtService.generateToken(waiter.getEmail());

    MvcResult action = mockMvc.perform(
            MockMvcRequestBuilders.patch(URL + "/" + customer.getId() + "/profile")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(body))
                .accept(MediaType.APPLICATION_JSON))
        .andReturn();

    assertEquals(HttpStatus.FORBIDDEN.value(), action.getResponse().getStatus());
  }
}
