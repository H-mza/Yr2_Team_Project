package com.teamproject8.backend.dto.request;

import com.teamproject8.backend.validation.ValidEmail;
import com.teamproject8.backend.validation.ValidName;
import com.teamproject8.backend.validation.ValidPassword;
import jakarta.validation.constraints.NotBlank;

/**
 * DTO to request user registration.
 */
public class RegisterRequest {

  @NotBlank
  @ValidName
  private String name;

  @NotBlank
  @ValidEmail
  private String email;

  @NotBlank
  @ValidPassword
  private String password;

  /**
   * All args constructor.
   *
   * @param name Name of user.
   * @param email Email of user.
   * @param password Plaintext password of user.
   */
  public RegisterRequest(String name, String email, String password) {
    this.name = name;
    this.email = email;
    this.password = password;
  }

  /**
   * Empty constructor.
   */
  public RegisterRequest() {
  }

  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
  }

  public String getEmail() {
    return email;
  }

  public void setEmail(String email) {
    this.email = email;
  }

  public String getPassword() {
    return password;
  }

  public void setPassword(String password) {
    this.password = password;
  }
}
