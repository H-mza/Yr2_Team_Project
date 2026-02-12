package com.teamproject8.backend.models;

import jakarta.persistence.Entity;

/**
 * Represents a waiter in the system. A waiter can confirm or cancel orders and update menu items.
 */
@Entity
public class Waiter extends User {
  private boolean onShift;

  /**
   * Default constructor required by JPA.
   */
  public Waiter() {
    super();
  }

  /**
   * Constructs a Waiter with the given attributes.
   *
   * @param id the unique identifier of the waiter
   * @param name the name of the waiter
   * @param email the email of the waiter
   * @param passwordHash the hashed password of the waiter
   * @param onShift to check waiter on shift
   */
  public Waiter(Long id, String name, String email, String passwordHash, boolean onShift) {
    super(id, name, email, passwordHash);
    this.onShift = onShift;
  }

  public boolean isOnShift() {
    return onShift;
  }

  public void setOnShift(boolean onShift) {
    this.onShift = onShift;
  }
}


