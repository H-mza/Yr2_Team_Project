package com.teamproject8.backend.models;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.teamproject8.backend.models.enums.OrderStatus;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.hibernate.annotations.CreationTimestamp;
import org.jspecify.annotations.Nullable;

/**
 * Represents an order made by a customer.
 */
@Entity
@Table(name = "orders")
public class Order {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @CreationTimestamp
  private LocalDateTime creationTime;

  private Long tableNumber;

  @Enumerated(EnumType.STRING)
  private OrderStatus status;

  @ManyToOne(fetch = FetchType.EAGER)
  @JoinColumn(name = "customer_id")
  private Customer customer;

  @ManyToOne(fetch = FetchType.EAGER)
  @JoinColumn(name = "waiter_id")
  private WaiterStaff waiter;

  @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
  @JsonManagedReference("order-omi")
  private List<OrderMenuItem> orderMenuItems = new ArrayList<>();

  /**
   * Constructs an order with null attributes.
   */
  public Order() {
  }

  /**
   * Constructs an order with given attributes.
   *
   * @param id           The unique identifier for an order.
   * @param customer     The customer an order is associated with
   * @param creationTime The time at the creation of the order.
   * @param tableNumber  The table number the order should be delivered to.
   * @param status       The status of the order.
   */
  public Order(Long id, Customer customer, LocalDateTime creationTime, Long tableNumber,
               OrderStatus status) {
    this.id = id;
    this.customer = customer;
    this.creationTime = creationTime;
    this.tableNumber = tableNumber;
    this.status = status;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || !(o instanceof Order)) {
      return false;
    }
    Order that = (Order) o;
    return id != null && id.equals(that.getId());
  }

  @Override
  public int hashCode() {
    if (id == null) {
      System.identityHashCode(this);
    }
    return id.hashCode();
  }

  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public Customer getCustomer() {
    return customer;
  }

  public void setCustomer(Customer customer) {
    this.customer = customer;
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

  public List<OrderMenuItem> getOrderMenuItems() {
    return orderMenuItems;
  }

  public void setOrderMenuItems(List<OrderMenuItem> orderMenuItems) {
    this.orderMenuItems = orderMenuItems;
  }

  public WaiterStaff getWaiter() {
    return waiter;
  }

  public void setWaiter(WaiterStaff waiter) {
    this.waiter = waiter;
  }

  /**
   * This method calculates the total price of an order.
   *
   * @return the price of an order.
   */
  public @Nullable Long getPrice() {
    if (orderMenuItems.size() == 0) {
      return null;
    }

    Long sum = 0L;
    for (OrderMenuItem orderMenuItem : orderMenuItems) {
      if (orderMenuItem.getMenuItem().getPrice() != null) {
        sum += orderMenuItem.getMenuItem().getPrice() * orderMenuItem.getQuantity();
      }
    }

    return sum;
  }

  /**
   * This method adds an item to the order.
   *
   * @param item The item to be added to the order.
   */
  public void addItem(MenuItem item) {
    for (OrderMenuItem orderMenuItem : orderMenuItems) {
      if (orderMenuItem.getMenuItem().equals(item)) {
        orderMenuItem.incrementQuantity();
        return;
      }
    }
    OrderMenuItem newOrderMenuItem = new OrderMenuItem(this, item, 1L);
    orderMenuItems.add(newOrderMenuItem);
    item.addOrderMenuItem(newOrderMenuItem);
  }

  /**
   * This method removes an item from the order.
   *
   * @param item The item to be removed from the order.
   */
  public void removeItem(MenuItem item) {
    for (OrderMenuItem orderMenuItem : orderMenuItems) {
      if (orderMenuItem.getMenuItem().equals(item)) {
        orderMenuItem.decrementQuantity();
        if (orderMenuItem.getQuantity() == 0) {
          orderMenuItems.remove(orderMenuItem);
          item.getOrderMenuItems().remove(orderMenuItem);
        }
        return;
      }
    }
  }

}
