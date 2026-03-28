package com.teamproject8.backend.models;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;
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
  @JsonBackReference("order-omi")
  private Order order;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "menuitem_id")
  @JsonManagedReference("menuitem-omi")
  private MenuItem menuItem;

  private Long quantity;
  private String customisation;
  private Long unitPrice;

  /**
   * This is the empty constructor for the OrderMenuItem class.
   */
  public OrderMenuItem() {

  }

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

  public Order getOrder() {
    return order;
  }

  public void setOrder(Order order) {
    this.order = order;
  }

  public MenuItem getMenuItem() {
    return menuItem;
  }

  public void setMenuItem(MenuItem menuItem) {
    this.menuItem = menuItem;
  }

  public Long getQuantity() {
    return quantity;
  }

  public void setQuantity(Long quantity) {
    this.quantity = quantity;
  }

  public String getCustomisation() {
    return customisation;
  }

  public void setCustomisation(String customisation) {
    this.customisation = customisation;
  }

  public Long getUnitPrice() {
    return unitPrice;
  }

  public void setUnitPrice(Long unitPrice) {
    this.unitPrice = unitPrice;
  }

  /**
   * This increases the quantity of an item in an order by one.
   */
  public void incrementQuantity() {
    if (this.quantity != null) {
      this.quantity++;
    } else {
      this.quantity = 1L;
    }
  }

  /**
   * This decreases the quantity of an item in an order by one.
   */
  public void decrementQuantity() {
    if (this.quantity != null && this.quantity > 0) {
      this.quantity--;
    } else {
      this.quantity = 0L;
    }
  }

  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }
}
