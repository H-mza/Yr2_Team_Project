package com.teamproject8.backend.dto;

import java.util.List;

/**
 * DTO for Customer.
 * Extends UserInfoDto.
 */
public class CustomerDto extends UserInfoDto {

  /**
   * Empty constructor.
   */
  public CustomerDto() {
  }

  /**
   * All args constructor.
   *
   * @param id    ID of user.
   * @param name  Name of user.
   * @param email Email of user.
   * @param roles List of user roles.
   */
  public CustomerDto(
      Long id,
      String name,
      String email,
      List<String> roles
  ) {
    super(id, name, email, roles);
  }
}
