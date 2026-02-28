package com.teamproject8.backend.models;

import jakarta.persistence.Entity;

/**
 * Represents a customer ordering from the restaurant.
 */
@Entity
public class Customer extends UserInfo {
  private String roles = "ROLE_CUSTOMER";
}
