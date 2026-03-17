package com.teamproject8.backend.config;

import com.teamproject8.backend.factory.UserFactory;
import com.teamproject8.backend.service.UserInfoService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

/**
 * Set up some starter data for staff accounts.
 */
@Configuration
public class DataInit {

  private final String adminEmail = "admin@example.com";
  private final String waiterEmail = "waiter@example.com";
  private final String kitchenEmail = "kitchen@example.com";

  @Bean
  CommandLineRunner insertStaff(
      UserInfoService userInfoService,
      UserFactory userFactory
  ) {
    return args -> {
      try {
        userInfoService.loadUserByUsername(adminEmail);
      } catch (UsernameNotFoundException e) {
        userInfoService.addUser(
            userFactory.admin(null, "Admin Name", adminEmail, "Password123", false));
      }

      try {
        userInfoService.loadUserByUsername(waiterEmail);
      } catch (UsernameNotFoundException e) {
        userInfoService.addUser(
            userFactory.waiter(null, "Waiter Name", waiterEmail, "Password123", false));
      }

      try {
        userInfoService.loadUserByUsername(kitchenEmail);
      } catch (UsernameNotFoundException e) {
        userInfoService.addUser(
            userFactory.kitchen(null, "Kitchen Name", kitchenEmail, "Password123", false));
      }
    };
  }
}
