package com.teamproject8.backend.models;

import com.teamproject8.backend.validation.ValidEmail;
import com.teamproject8.backend.validation.ValidName;
import com.teamproject8.backend.validation.ValidPassword;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * A base class representing a user, which will be inherited by concrete users.
 */
@Entity
@Table(name = "users")
@Inheritance(strategy = InheritanceType.JOINED)
public class UserInfo {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ValidName
  private String name;

  @ValidEmail
  private String email;

  @ValidPassword
  private String password;

  private String roles = "";

  /**
   * Construct a User with null attributes.
   */
  public UserInfo() {
  }

  /**
   * Construct a User with given attributes.
   *
   * @param id   ID of user
   * @param name name of user
   * @param email email of user
   * @param password password of user
   */
  public UserInfo(Long id, String name, String email, String password) {
    this.id = id;
    this.name = name;
    this.email = email;
    this.password = password;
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

  public String getPassword() {
    return password;
  }

  public void setPassword(String password) {
    this.password = password;
  }

  public String getRoles() {
    return roles;
  }

  public void setRoles(String roles) {
    this.roles = roles;
  }
}
