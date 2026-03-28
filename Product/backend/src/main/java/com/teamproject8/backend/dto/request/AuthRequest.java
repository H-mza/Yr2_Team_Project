package com.teamproject8.backend.dto.request;

import jakarta.validation.constraints.NotBlank;

/**
 * Contains user information for authentication.
 */
public class AuthRequest {

  @NotBlank(message = "Username is required")
  private String username;

  @NotBlank(message = "Password is required")
  private String password;

  /**
   * Construct an AuthRequest with null attributes.
   */
  public AuthRequest() {}

  /**
   * Construct an AuthRequest with given attributes.
   *
   * @param username The username to authenticate.
   * @param password The matching password.
   */
  public AuthRequest(String username, String password) {
    this.username = username;
    this.password = password;
  }

  public String getUsername() {
    return username;
  }

  public void setUsername(String username) {
    this.username = username;
  }

  public String getPassword() {
    return password;
  }

  public void setPassword(String password) {
    this.password = password;
  }
}
