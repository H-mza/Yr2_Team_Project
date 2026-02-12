package com.teamproject8.backend.models;

/**
 * A base class representing a user, which will be inherited by concrete users.
 */
public class User {

  private Long id;
  private String name;
  private String email;
  private String passwordHash;

  /**
   * Construct a User with null attributes.
   */
  public User() {
  }

  /**
   * Construct a User with given attributes.
   *
   * @param id   ID of user
   * @param name name of user
   * @param email email of user
   * @param passwordHash password hash of user
   */
  public User(long id, String name, String email, String passwordHash) {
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
