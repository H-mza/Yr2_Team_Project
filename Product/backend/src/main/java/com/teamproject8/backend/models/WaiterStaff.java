package com.teamproject8.backend.models;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents a Waiter.
 * Waiters can edit the menu, create/edit/close orders, respond to alerts.
 */
@Entity
public class WaiterStaff extends Staff {
  @OneToMany(mappedBy = "waiter", cascade = CascadeType.ALL, orphanRemoval = true)
  private List<Order> orders = new ArrayList<>();

  public List<Order> getOrders() {
    return orders;
  }

  public void setOrders(List<Order> orders) {
    this.orders = orders;
  }
}
