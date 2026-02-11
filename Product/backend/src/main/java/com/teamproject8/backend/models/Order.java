package com.teamproject8.backend.models;

import java.time.LocalDateTime;

/**
 * Represents an order made by a customer.
 */
public class Order {

  private Long id;
  private Long customerId;
  private LocalDateTime creationTime;
  private Long tableNumber;
  private String status;

  /**
   * Constructs an order with null attributes.
   */
  public Order() {}

  /**
   * Constructs a customer with given attributes.
   *
   * @param id The unique identifier for an order.
   * @param customerId The unique identifier of the customer an order is associated with
   * @param creationTime The time at the creation of the order.
   * @param tableNumber The table number the order should be delivered to.
   * @param status The status of the order.
   */
  public Order(Long id, Long customerId, LocalDateTime creationTime, Long tableNumber,
      String status) {
    this.id = id;
    this.customerId = customerId;
    this.creationTime = creationTime;
    this.tableNumber = tableNumber;
    this.status = status;
  }

  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public Long getCustomerId() {
    return customerId;
  }

  public void setCustomerId(Long customerId) {
    this.customerId = customerId;
  }

  public LocalDateTime getCreationTime() {
    return creationTime;
  }

  public void setCreationTime(LocalDateTime creationTime) {
    this.creationTime = creationTime;
  }

  public Long getTableNumber() {
    return tableNumber;
  }

  public void setTableNumber(Long tableNumber) {
    this.tableNumber = tableNumber;
  }

  public String getStatus() {
    return status;
  }

  public void setStatus(String status) {
    this.status = status;
  }

}
