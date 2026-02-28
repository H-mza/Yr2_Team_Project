package com.teamproject8.backend.models;

import jakarta.persistence.Entity;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;

/**
 * Represents a staff member.
 * A staff is someone who works for the restaurant.
 */
@Entity
@Inheritance(strategy = InheritanceType.JOINED)
public class Staff extends UserInfo {
  private boolean onShift;

  /**
   * Default constructor required by JPA.
   */
  public Staff() {
    super();
  }

  /**
   * Constructs a Staff with the given attributes.
   *
   * @param id the unique identifier of the staff
   * @param name the name of the staff
   * @param email the email of the staff
   * @param password the password of the staff
   * @param onShift to check staff on shift
   */
  public Staff(Long id, String name, String email, String password, boolean onShift) {
    super(id, name, email, password);
    this.onShift = onShift;
  }

  public boolean isOnShift() {
    return onShift;
  }

  public void setOnShift(boolean onShift) {
    this.onShift = onShift;
  }
}


