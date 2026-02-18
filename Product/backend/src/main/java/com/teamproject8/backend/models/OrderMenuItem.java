package com.teamproject8.backend.models;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import java.util.Objects;

/**
 * This class represents the intermediate table between MenuItem and Order.
 */
@Entity
public class OrderMenuItem {
  
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "order_id")
  private Order order;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "menuitem_id")
  private MenuItem menuItem;

  private Long quantity;

  /**
   * This is the constructor for the OrderMenuItem class.
   *
   * @param order The order the menu item is on.
   * @param menuItem The item in the order.
   * @param quantity The number of items in the order.
   */
  public OrderMenuItem(Order order, MenuItem menuItem, Long quantity) {
    this.order = order;
    this.menuItem = menuItem;
    this.quantity = quantity;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (!(o instanceof OrderMenuItem)) {
      return false;
    }
    OrderMenuItem that = (OrderMenuItem) o;
    return Objects.equals(order.getId(), that.order.getId())
        && Objects.equals(menuItem.getId(), that.menuItem.getId());
  }

  @Override
  public int hashCode() {
    return Objects.hash(order.getId(), menuItem.getId());
  }

  public Long getQuantity() {
    return quantity;
  }

  public void setQuantity(Long quantity) {
    this.quantity = quantity;
  }

}
