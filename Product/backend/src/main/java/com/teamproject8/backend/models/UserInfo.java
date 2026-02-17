package com.teamproject8.backend.models;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;

/**
 * A base class representing a user, which will be inherited by concrete users.
 */
@Entity
@Inheritance(strategy = InheritanceType.JOINED)
public abstract class UserInfo {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;
  private String name;
  @Column(unique = true, nullable = false)
  private String email;
  private String passwordHash;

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
   * @param passwordHash password hash of user
   */
  public UserInfo(Long id, String name, String email, String passwordHash) {
    this.id = id;
    this.name = name;
    this.email = email;
    this.passwordHash = passwordHash;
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

  public String getPasswordHash() {
    return passwordHash;
  }

  public void setPasswordHash(String passwordHash) {
    this.passwordHash = passwordHash;
  }
}
