package com.teamproject8.backend.dto.request;

import com.teamproject8.backend.validation.ValidPassword;

/**
 * DTO to request password change.
 */
public class UpdatePasswordRequest {

  @ValidPassword
  private String password;

  /**
   * Construct with password string.
   *
   * @param password The password.
   */
  public UpdatePasswordRequest(String password) {
    this.password = password;
  }

  public String getPassword() {
    return password;
  }

  public void setPassword(String password) {
    this.password = password;
  }
}
