package com.teamproject8.backend.dto;

import java.util.List;

/**
 * DTO for Waiter.
 * Extends UserInfoDto, adding onShift field.
 */
public class WaiterDto extends UserInfoDto {

  private Boolean onShift;

  /**
   * Empty constructor.
   */
  public WaiterDto() {}

  /**
   * All args constructor.
   *
   * @param id ID of waiter.
   * @param name Name of waiter.
   * @param email Email of waiter.
   * @param roles List of waiter roles.
   * @param onShift OnShift status of waiter.
   */
  public WaiterDto(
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
