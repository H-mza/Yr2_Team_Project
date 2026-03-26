package com.teamproject8.backend.models;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany;
import java.util.List;

/**
 * Represents a dietary restriction that can apply to a menu item.
 */
@Entity
public class DietaryRestriction {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;
  private String name;

  @JsonIgnore
  @ManyToMany(mappedBy = "dietaryRestrictions")
  private List<MenuItem> menuItems;

  /**
   * Construct a DietaryRestriction with null attributes.
   */
  public DietaryRestriction() {
  }

  /**
   * Construct a DietaryRestriction with given attributes.
   *
   * @param id   ID of dietary restriction
   * @param name name of dietary restriction
   */
  public DietaryRestriction(Long id, String name) {
    this.id = id;
    this.name = name;
  }

  public Long getId() {
    return id;
  }

  public String getName() {
    return name;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public void setName(String name) {
    this.name = name;
  }

  public List<MenuItem> getMenuItems() {
    return menuItems;
  }

  public void setMenuItems(List<MenuItem> menuItems) {
    this.menuItems = menuItems;
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof DietaryRestriction dietaryRestriction)) {
      return false;
    }
    return this.id.equals(dietaryRestriction.getId());
  }

  @Override
  public int hashCode() {
    return this.id.hashCode();
  }
}
