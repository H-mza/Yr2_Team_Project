package com.teamproject8.backend.models;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents a customer ordering from the restaurant.
 */
@Entity
public class Customer extends UserInfo {

  @OneToMany(mappedBy = "customer", cascade = CascadeType.ALL, orphanRemoval = true)
  private List<Order> orders = new ArrayList<>();

  /**
   * No args contructor.
   */
  public Customer() {
  }

  /**
   * All args constructor.
   *
   * @param id       ID of user
   * @param name     name of user
   * @param email    email of user
   * @param password password of user
   * @param orders   list of user's orders
   */
  public Customer(
      Long id,
      String name,
      String email,
      String password,
      List<Order> orders
  ) {
    super(id, name, email, password);
    this.orders = orders;
  }

  public List<Order> getOrders() {
    return orders;
  }

  public void setOrders(List<Order> orders) {
    this.orders = orders;
  }
}
