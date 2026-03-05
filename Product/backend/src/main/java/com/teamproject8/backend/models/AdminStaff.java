package com.teamproject8.backend.models;

import jakarta.persistence.Entity;

/**
 * Represents an Admin.
 * Admins can manage staff logins.
 */
@Entity
public class AdminStaff extends Staff {
  private String roles = "ROLE_ADMIN";
}
