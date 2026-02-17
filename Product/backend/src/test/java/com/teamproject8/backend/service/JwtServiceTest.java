package com.teamproject8.backend.service;

import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests for JwtService.
 */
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
}
