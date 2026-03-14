package com.teamproject8.backend.config;

import com.teamproject8.backend.factory.UserFactory;
import com.teamproject8.backend.service.UserInfoService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.dao.DataIntegrityViolationException;

/**
 * Set up some starter data for staff accounts.
 */
@Configuration
public class DataInit {

  private final String ADMIN_EMAIL = "admin@example.com";
  private final String WAITER_EMAIL = "waiter@example.com";
  private final String KITCHEN_EMAIL = "kitchen@example.com";

  @Bean
  CommandLineRunner insertStaff(
      UserInfoService userInfoService,
      UserFactory userFactory
  ) {
    return args -> {
      try {
        userInfoService.addUser(
            userFactory.admin(null, "Admin Name", ADMIN_EMAIL, "Password123", false));
      } catch (DataIntegrityViolationException e) {}
      try {
        userInfoService.addUser(
            userFactory.waiter(null, "Waiter Name", WAITER_EMAIL, "Password123", false));
      } catch (DataIntegrityViolationException e) {}
      try {
        userInfoService.addUser(
            userFactory.kitchen(null, "Kitchen Name", KITCHEN_EMAIL, "Password123", false));
      } catch (DataIntegrityViolationException e) {}
    };
  }
}
