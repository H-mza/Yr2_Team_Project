package com.teamproject8.backend.models;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class Waiter extends User {

  @Override
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  public Long getId() {
      return super.getId();
  }

  private boolean onShift;

  public Waiter() {
      super();
  }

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


