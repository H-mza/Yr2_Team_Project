package com.teamproject8.backend.models;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Represents a Password field for a user with proper validation.
 */
@Embeddable
public class Password {

  @NotBlank(message = "Password is required")
  @Size(min = 8, max = 72, message = "Password must be between 8 and 72 characters")
  @Pattern(
      regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d).+$",
      message = "Password must contain at least one uppercase letter,"
          + " one lowercase letter, and one digit")
  @Column(name = "password")
  private String password;

  /**
   * Construct with password.
   *
   * @param password The password.
   */
  public Password(String password) {
    this.password = password;
  }

  /**
   * Empty constructor.
   */
  public Password() {
  }

  public String getPassword() {
    return password;
  }

  public void setPassword(String password) {
    this.password = password;
  }
}
