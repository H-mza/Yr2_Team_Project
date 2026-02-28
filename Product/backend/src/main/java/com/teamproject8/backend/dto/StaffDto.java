package com.teamproject8.backend.dto;

import java.util.List;

/**
 * DTO for Staff.
 * Extends UserInfoDto, adding onShift field.
 */
public class StaffDto extends UserInfoDto {

  private Boolean onShift;

  /**
   * Empty constructor.
   */
  public StaffDto() {}

  /**
   * All args constructor.
   *
   * @param id ID of staff.
   * @param name Name of staff.
   * @param email Email of staff.
   * @param roles List of staff roles.
   * @param onShift OnShift status of staff.
   */
  public StaffDto(
      Long id,
      String name,
      String email,
      List<String> roles,
      Boolean onShift
  ) {
    super(id, name, email, roles);
    this.onShift = onShift;
  }

  public Boolean getOnShift() {
    return onShift;
  }

  public void setOnShift(Boolean onShift) {
    this.onShift = onShift;
  }
}
