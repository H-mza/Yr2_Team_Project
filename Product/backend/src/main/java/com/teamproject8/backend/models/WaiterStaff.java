package com.teamproject8.backend.models;

import jakarta.persistence.Entity;

/**
 * Represents a Waiter.
 * Waiters can edit the menu, create/edit/close orders, respond to alerts.
 */
@Entity
public class WaiterStaff extends Staff {
  private String roles = "ROLE_WAITER";
}
