package com.teamproject8.backend.dto;

import java.util.List;

/**
 * DTO interface for UserInfo subclasses.
 * Omits password for security.
 */
public class UserInfoDto {

  private Long id;
  private String name;
  private String email;
  private List<String> roles;

  /**
   * Empty constructor.
   */
  public UserInfoDto() {}

  /**
   * All args constructor.
   *
   * @param id ID of user.
   * @param name Name of user.
   * @param email Email of user.
   * @param roles List of user roles.
   */
  public UserInfoDto(
      Long id,
      String name,
      String email,
      List<String> roles
  ) {
    this.id = id;
    this.name = name;
    this.email = email;
    this.roles = roles;
  }

  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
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

  public List<String> getRoles() {
    return roles;
  }

  public void setRoles(List<String> roles) {
    this.roles = roles;
  }
}
