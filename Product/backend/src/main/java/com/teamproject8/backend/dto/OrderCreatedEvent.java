package com.teamproject8.backend.dto;

public class OrderCreatedEvent {

  private Long orderId;
  private Long tableNumber;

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