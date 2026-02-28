package com.teamproject8.backend.models;

import jakarta.persistence.Entity;

/**
 * Represents a Kitchen Staff.
 * Kitchen Staff can change order status and notify when orders are ready.
 */
@Entity
public class KitchenStaff extends Staff {
  private String roles = "ROLE_KITCHEN";
}
