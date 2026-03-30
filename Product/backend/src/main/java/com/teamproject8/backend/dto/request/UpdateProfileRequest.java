package com.teamproject8.backend.dto.request;

import com.teamproject8.backend.validation.ValidName;
import jakarta.validation.constraints.NotBlank;

/**
 * DTO to update a user's display name.
 */
public class UpdateProfileRequest {

  @NotBlank(message = "Name is required")
  @ValidName
  private String name;

  public UpdateProfileRequest() {
  }

  public UpdateProfileRequest(String name) {
    this.name = name;
  }

  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
  }
}
