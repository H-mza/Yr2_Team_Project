package com.teamproject8.backend.models;

import com.teamproject8.backend.models.enums.OrderStatus;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Represents an order made by a customer.
 */
@Entity
@Table(name = "orders")
public class Order {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;
  private LocalDateTime creationTime;
  private Long tableNumber;

  @Enumerated(EnumType.STRING)
  private OrderStatus status;

  // @ManyToOne(fetch = FetchType.LAZY)
  // @JoinColumn(name = "customer_id")
  private Long customerId;

  @ManyToMany(fetch = FetchType.LAZY)
  @JoinTable(name = "order_menuitem", joinColumns = @JoinColumn(name = "order_id"),
      inverseJoinColumns = @JoinColumn(name = "menuitem_id"))
  private List<MenuItem> menuItems;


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
      OrderStatus status) {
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

  public OrderStatus getStatus() {
    return status;
  }

  public void setStatus(OrderStatus status) {
    this.status = status;
  }

  public List<MenuItem> getMenuItems() {
    return menuItems;
  }

  public void setMenuItems(List<MenuItem> menuItems) {
    this.menuItems = menuItems;
  }

}
