package com.teamproject8.backend.dto;

/**
 * Event representing a created order.
 */
public class OrderCreatedEvent {

  private Long orderId;
  private Long tableNumber;

  /**
   * Creates a new order-created event.
   *
   * @param orderId the order ID
   * @param tableNumber the table number
   */
  public OrderCreatedEvent(Long orderId, Long tableNumber) {
    this.orderId = orderId;
    this.tableNumber = tableNumber;
  }

  public Long getOrderId() {
    return orderId;
  }

  public Long getTableNumber() {
    return tableNumber;
  }
}