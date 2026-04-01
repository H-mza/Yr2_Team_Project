package com.teamproject8.backend.models;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import java.util.ArrayList;
import java.util.List;


/**
 * Represents an item on the restaurant menu.
 */
@Entity
public class MenuItem {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;
  private String name;
  private String description;
  private Long price;
  private Long costToCreate;
  private Long calories;
  private Long stock;
  private String imageUrl;

  @ManyToOne(fetch = FetchType.EAGER)
  @JoinColumn(name = "menucategory_id")
  private MenuCategory menuCategory;

  @ManyToMany(fetch = FetchType.EAGER)
  @JoinTable(name = "menuitem_dietaryrestriction", joinColumns = @JoinColumn(name = "menuitem_id"),
      inverseJoinColumns = @JoinColumn(name = "dietaryrestriction_id"))
  private List<DietaryRestriction> dietaryRestrictions;

  @ManyToMany(fetch = FetchType.EAGER)
  @JoinTable(name = "menuitem_allergen", joinColumns = @JoinColumn(name = "menuitem_id"),
      inverseJoinColumns = @JoinColumn(name = "allergen_id"))
  private List<Allergen> allergens;

  @OneToMany(mappedBy = "menuItem", cascade = CascadeType.ALL)
  @JsonBackReference("menuitem-omi")
  private List<OrderMenuItem> orderMenuItems = new ArrayList<>();

  /**
   * Construct a MenuItem with null attributes.
   */
  public MenuItem() {

  }

  /**
   * Construct a MenuItem with given attributes.
   *
   * @param id          ID of item
   * @param name        name of item
   * @param description description of item
   * @param price       price of item
   * @param calories    number of calories of item
   * @param stock       amount of item in stock
   */
  public MenuItem(Long id, String name, String description, Long price, Long calories,
                  Long stock) {
    this.id = id;
    this.name = name;
    this.description = description;
    this.price = price;
    this.calories = calories;
    this.stock = stock;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || !(o instanceof MenuItem)) {
      return false;
    }
    MenuItem that = (MenuItem) o;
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

  public String getName() {
    return name;
  }

  public String getDescription() {
    return description;
  }

  public Long getPrice() {
    return price;
  }

  public Long getCalories() {
    return calories;
  }

  public Long getStock() {
    return stock;
  }

  public MenuCategory getMenuCategory() {
    return menuCategory;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public void setName(String name) {
    this.name = name;
  }

  public void setDescription(String description) {
    this.description = description;
  }

  public void setPrice(Long price) {
    this.price = price;
  }

  public void setCalories(Long calories) {
    this.calories = calories;
  }

  public void setStock(Long stock) {
    this.stock = stock;
  }

  public void setMenuCategory(MenuCategory menuCategory) {
    this.menuCategory = menuCategory;
  }

  public List<DietaryRestriction> getDietaryRestrictions() {
    return dietaryRestrictions;
  }

  public void setDietaryRestrictions(List<DietaryRestriction> dietaryRestrictions) {
    this.dietaryRestrictions = dietaryRestrictions;
  }

  public List<Allergen> getAllergens() {
    return allergens;
  }

  public void setAllergens(List<Allergen> allergens) {
    this.allergens = allergens;
  }

  public List<OrderMenuItem> getOrderMenuItems() {
    return orderMenuItems;
  }

  public void setOrderMenuItems(List<OrderMenuItem> orderMenuItems) {
    this.orderMenuItems = orderMenuItems;
  }

  public Long getCostToCreate() {
    return costToCreate;
  }

  public void setCostToCreate(Long costToCreate) {
    this.costToCreate = costToCreate;
  }

  /**
   * This helper method is called to keep MenuItem's OMIs up to date.
   *
   * @param omi the OrderMenuItem to be added to orderMenuItems.
   */
  public void addOrderMenuItem(OrderMenuItem omi) {
    orderMenuItems.add(omi);
    omi.setMenuItem(this);
  }

  public String getImageUrl() {
    return imageUrl;
  }

  public void setImageUrl(String imageUrl) {
    this.imageUrl = imageUrl;
  }

  /**
   * Minimum selling price (pence) so gross margin on selling price is at least 60%:
   * (price − cost) / price ≥ 0.6 ⇒ price ≥ cost / 0.4.
   * Uses ceiling so integer pence meets the floor.
   */
  public Long getRecommendedPrice() {
    if (costToCreate == null || costToCreate <= 0) {
      return null;
    }
    return (long) Math.ceil(costToCreate / 0.4);
  }

}
