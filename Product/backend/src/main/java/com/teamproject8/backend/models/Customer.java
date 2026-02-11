package com.teamproject8.backend.models;

/**
 * Represents a customer ordering from the restaurant.
 */
public class Customer {

  private Long id;
  private String name;
  private String email;
  private String passwordHash;

  /**
   * Construct a Customer with null attributes.
   */
  public Customer() {
  }

  /**
   * Construct a Customer with given attributes.
   *
   * @param id   ID of customer
   * @param name name of customer
   * @param email email of customer
   * @param passwordHash password hash of customer
   */
  public Customer(long id, String name, String email, String passwordHash) {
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
