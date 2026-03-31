package com.teamproject8.backend.service;

import com.teamproject8.backend.dto.request.RegisterRequest;
import com.teamproject8.backend.factory.UserFactory;
import com.teamproject8.backend.models.AdminStaff;
import com.teamproject8.backend.dto.request.AuthRequest;
import com.teamproject8.backend.models.Customer;
import com.teamproject8.backend.models.KitchenStaff;
import com.teamproject8.backend.models.Staff;
import com.teamproject8.backend.models.UserInfo;
import com.teamproject8.backend.models.WaiterStaff;
import com.teamproject8.backend.repository.UserInfoRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for UserInfoService.
 */
@SpringBootTest()
@AutoConfigureMockMvc()
@Transactional
@ActiveProfiles("test")
public class UserInfoServiceTest {

  @Autowired
  private UserInfoRepository userInfoRepository;
  @Autowired
  private UserInfoService userInfoService;
  @Autowired
  private UserFactory userFactory;
  @Autowired
  private PasswordEncoder passwordEncoder;

  @Test
  void testRegisterCustomer() {
    RegisterRequest registerRequest = new RegisterRequest(
        "My name",
        "email@example.com",
        "Password123"
    );
    Customer customer = userInfoService.registerCustomer(registerRequest);
    assertEqualsRegisterRequest(registerRequest, customer);
    assertEqualsRegisterRequest(registerRequest,
        userInfoRepository.findByEmail(customer.getEmail()).get());
  }

  @Test
  void testRegisterWaiterStaff() {
    RegisterRequest registerRequest = new RegisterRequest(
        "My name",
        "email@example.com",
        "Password123"
    );
    WaiterStaff waiterStaff = userInfoService.registerWaiterStaff(registerRequest);
    assertEqualsRegisterRequest(registerRequest, waiterStaff);
    assertEqualsRegisterRequest(registerRequest,
        userInfoRepository.findByEmail(waiterStaff.getEmail()).get());
  }

  @Test
  void testRegisterKitchenStaff() {
    RegisterRequest registerRequest = new RegisterRequest(
        "My name",
        "email@example.com",
        "Password123"
    );
    KitchenStaff kitchenStaff = userInfoService.registerKitchenStaff(registerRequest);
    assertEqualsRegisterRequest(registerRequest, kitchenStaff);
    assertEqualsRegisterRequest(registerRequest,
        userInfoRepository.findByEmail(kitchenStaff.getEmail()).get());
  }

  @Test
  void testRegisterAdminStaff() {
    RegisterRequest registerRequest = new RegisterRequest(
        "My name",
        "email@example.com",
        "Password123"
    );
    AdminStaff adminStaff = userInfoService.registerAdminStaff(registerRequest);
    assertEqualsRegisterRequest(registerRequest, adminStaff);
    assertEqualsRegisterRequest(registerRequest,
        userInfoRepository.findByEmail(adminStaff.getEmail()).get());
  }

  @Test
  void testIsAuthenticated() {
    RegisterRequest registerRequest = new RegisterRequest(
        "My name",
        "email@example.com",
        "Password123"
    );
    AdminStaff user = userInfoService.registerAdminStaff(registerRequest);
    AuthRequest authRequest = new AuthRequest(
        user.getEmail(), registerRequest.getPassword());
    assertTrue(userInfoService.isAuthenticated(authRequest));
  }

  @Test
  void testIsAuthenticatedBadCredentials() {
    RegisterRequest registerRequest = new RegisterRequest(
        "My name",
        "email@example.com",
        "Password123"
    );
    AdminStaff user = userInfoService.registerAdminStaff(registerRequest);
    AuthRequest authRequest = new AuthRequest(
        user.getEmail(), "BAD_PASSWORD");
    assertThrows(BadCredentialsException.class, () ->
        userInfoService.isAuthenticated(authRequest)
    );
  }

  @Test
  void testDelete() {
    RegisterRequest registerRequest = new RegisterRequest(
        "My name",
        "email@example.com",
        "Password123"
    );
    AdminStaff user = userInfoService.registerAdminStaff(registerRequest);
    userInfoService.delete(user.getId());
    assertFalse(userInfoRepository.existsById(user.getId()));
  }

  @Test
  void testGetId() {
    RegisterRequest registerRequest = new RegisterRequest(
        "My name",
        "email@example.com",
        "Password123"
    );
    AdminStaff user = userInfoService.registerAdminStaff(registerRequest);
    UserInfo get = userInfoService.get(user.getId());
    assertEquals(get.getId(), user.getId());
    assertEquals(get.getEmail(), user.getEmail());
  }

  @Test
  void testGetEmail() {
    RegisterRequest registerRequest = new RegisterRequest(
        "My name",
        "email@example.com",
        "Password123"
    );
    AdminStaff user = userInfoService.registerAdminStaff(registerRequest);
    UserInfo get = userInfoService.get(user.getEmail());
    assertEquals(get.getId(), user.getId());
    assertEquals(get.getEmail(), user.getEmail());
  }

  @Test
  void testLoadUserByUsername() {
    RegisterRequest registerRequest = new RegisterRequest(
        "My name",
        "email@example.com",
        "Password123"
    );
    AdminStaff user = userInfoService.registerAdminStaff(registerRequest);
    UserDetails userDetails = userInfoService.loadUserByUsername(user.getEmail());
    assertNotNull(userDetails);
    assertEquals(user.getEmail(), userDetails.getUsername());
    assertEquals(user.getPassword(), userDetails.getPassword());
  }

  @Test
  void testUpdatePassword() {
    RegisterRequest registerRequest = new RegisterRequest(
        "My name",
        "email@example.com",
        "Password123"
    );
    AdminStaff user = userInfoService.registerAdminStaff(registerRequest);
    String newPassword = "MyNewPassword";
    UserInfo updated = userInfoService.updatePassword(user, newPassword);
    assertTrue(passwordEncoder.matches(newPassword, updated.getPassword()));
  }

  @Test
  void testGetAllCustomers() {
    Map<Long, String> idEmailMap = new HashMap<>();
    int num = 10;
    for (int i = 0; i < num; i++) {
      RegisterRequest registerRequest = new RegisterRequest(
          "My name",
          "email" + i + "@example.com",
          "Password123"
      );
      Customer customer = userInfoService.registerCustomer(registerRequest);
      idEmailMap.put(customer.getId(), customer.getEmail());
    }

    List<Customer> allCustomers = userInfoService.getAllCustomers();
    assertEquals(num, allCustomers.size());

    for (Customer customer : allCustomers) {
      assertEquals(customer.getEmail(), idEmailMap.get(customer.getId()));
    }
  }

  @Test
  void testGetAllStaff() {
    Map<Long, String> idEmailMap = new HashMap<>();
    Map<Long, String> idRolesMap = new HashMap<>();
    int num = 10;
    for (int i = 0; i < num; i++) {
      RegisterRequest registerRequest = new RegisterRequest(
          "My name",
          "email" + i + "@example.com",
          "Password123"
      );
      Staff staff = switch (i % 3) {
        case 0 -> userInfoService.registerWaiterStaff(registerRequest);
        case 1 -> userInfoService.registerKitchenStaff(registerRequest);
        default -> userInfoService.registerAdminStaff(registerRequest);
      };

      idEmailMap.put(staff.getId(), staff.getEmail());
      idRolesMap.put(staff.getId(), staff.getRoles());
    }

    List<Staff> allStaff = userInfoService.getAllStaff();
    assertEquals(num, allStaff.size());

    for (Staff staff : allStaff) {
      assertEquals(staff.getEmail(), idEmailMap.get(staff.getId()));
      assertEquals(staff.getRoles(), idRolesMap.get(staff.getId()));
    }
  }

  private void assertEqualsRegisterRequest(
      RegisterRequest registerRequest,
      UserInfo user
  ) {
    assertNotNull(user);
    assertEquals(registerRequest.getName(), user.getName());
    assertEquals(registerRequest.getEmail(), user.getEmail());
    assertTrue(passwordEncoder.matches(registerRequest.getPassword(), user.getPassword()));
  }
}
