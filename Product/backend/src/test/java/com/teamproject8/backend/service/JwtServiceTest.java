package com.teamproject8.backend.service;

import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for JwtService.
 */
@Transactional
@ActiveProfiles("test")
public class JwtServiceTest {

  private final JwtService jwtService = new JwtService();

  @Test
  void generateToken_ValidEmail_ReturnsToken() {
    String email = "kevin@example.com";
    String token = jwtService.generateToken(email);
    assertEquals(email, jwtService.extractUsername(token));
  }

  @Test
  void validateToken_ValidToken_ReturnsTrue() {
    String email = "kevin@example.com";
    String token = jwtService.generateToken(email);

    UserDetails user = User
        .withUsername(email)
        .password("pass")
        .authorities("USER")
        .build();

    assertTrue(jwtService.validateToken(token, user));
  }

  @Test
  void validateToken_MismatchUser_ReturnsFalse() {
    String validEmail = "kevin@example.com";
    String invalidEmail = "invalid@example.com";

    String token = jwtService.generateToken(validEmail);

    UserDetails user = User
        .withUsername(invalidEmail)
        .password("pass")
        .authorities("USER")
        .build();

    assertFalse(jwtService.validateToken(token, user));
  }
}
