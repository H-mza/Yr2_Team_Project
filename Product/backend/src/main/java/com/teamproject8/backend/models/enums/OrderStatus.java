package com.teamproject8.backend.models.enums;

/**
 * This is an enum for the order class' status attribute. It defines which stage of creation a given
 * order is in.
 */
public enum OrderStatus {
  ORDERED, PREPARING, READY, DELIVERED, CANCELLED, COMPLETE
}
