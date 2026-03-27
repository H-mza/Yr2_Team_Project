package com.teamproject8.backend.models;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import java.util.List;

/**
 * Represents a category of menu items.
 */
@Entity
public class MenuCategory {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;
  private String name;
  private Long displayOrder;

  @JsonIgnore
  @OneToMany(mappedBy = "menuCategory", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
  private List<MenuItem> menuItems;

  /**
   * Construct a MenuCategory with null attributes.
   */
  public MenuCategory() {
  }

  /**
   * Construct a MenuCategory with given attributes.
   *
   * @param id           ID of category
   * @param name         name of category
   * @param displayOrder display order of category
   */
  public MenuCategory(Long id, String name, Long displayOrder) {
    this.id = id;
    this.name = name;
    this.displayOrder = displayOrder;
  }

  public Long getId() {
    return id;
  }

  public String getName() {
    return name;
  }

  public Long getDisplayOrder() {
    return displayOrder;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public void setName(String name) {
    this.name = name;
  }

  public void setDisplayOrder(Long displayOrder) {
    this.displayOrder = displayOrder;
  }

  public List<MenuItem> getMenuItems() {
    return menuItems;
  }

  public void setMenuItems(List<MenuItem> menuItems) {
    this.menuItems = menuItems;
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof MenuCategory menuCategory)) {
      return false;
    }
    return this.id.equals(menuCategory.getId());
  }

  @Override
  public int hashCode() {
    return this.id.hashCode();
  }
}
