package com.teamproject8.backend.models;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany;
import java.util.List;

/**
 * Represents an allergen that a menu item may have.
 */
@Entity
public class Allergen {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;
  private String name;

  @JsonIgnore
  @ManyToMany(mappedBy = "allergens")
  private List<MenuItem> menuItems;

  /**
   * Construct an Allergen with null attributes.
   */
  public Allergen() {
  }

  /**
   * Construct an Allergen with given attributes.
   *
   * @param id   ID of allergen
   * @param name name of allergen
   */
  public Allergen(Long id, String name) {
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
    if (!(o instanceof Allergen allergen)) {
      return false;
    }
    return this.id.equals(allergen.getId());
  }

  @Override
  public int hashCode() {
    return this.id.hashCode();
  }
}
