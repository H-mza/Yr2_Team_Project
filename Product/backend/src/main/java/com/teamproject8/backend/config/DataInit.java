package com.teamproject8.backend.config;

import com.teamproject8.backend.dto.request.RegisterRequest;
import com.teamproject8.backend.factory.UserFactory;
import com.teamproject8.backend.models.Allergen;
import com.teamproject8.backend.models.DietaryRestriction;
import com.teamproject8.backend.models.MenuCategory;
import com.teamproject8.backend.models.MenuItem;
import com.teamproject8.backend.repository.AllergenRepository;
import com.teamproject8.backend.repository.DietaryRestrictionRepository;
import com.teamproject8.backend.repository.MenuCategoryRepository;
import com.teamproject8.backend.repository.MenuItemRepository;
import com.teamproject8.backend.service.UserInfoService;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.data.rest.webmvc.ResourceNotFoundException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

/**
 * Set up some starter data for staff accounts.
 */
@Configuration
@Profile("!test")
public class DataInit {

  private final String adminEmail = "admin@example.com";
  private final String waiterEmail = "waiter@example.com";
  private final String kitchenEmail = "kitchen@example.com";
  private final String customerEmail = "customer@example.com";

  private final List<String> menuCategories = List.of(
      "STARTERS", "PIZZA", "SALADS", "SIDES", "DESSERTS", "DRINKS");
  private final List<String> allergens = List.of(
      "Dairy", "Gluten");
  private final List<String> dietaryRestrictions = List.of(
      "Vegetarian", "Vegan", "Non-Veg");

  @Bean
  @Order(1)
  CommandLineRunner insertUsers(
      UserInfoService userInfoService,
      UserFactory userFactory
  ) {
    return args -> {
      try {
        userInfoService.get(adminEmail);
      } catch (ResourceNotFoundException e) {
        userInfoService.registerAdminStaff(
            new RegisterRequest(
                "Admin Name", adminEmail, "Password123"));
      }

      try {
        userInfoService.get(waiterEmail);
      } catch (ResourceNotFoundException e) {
        userInfoService.registerWaiterStaff(
            new RegisterRequest(
              "Waiter Name", waiterEmail, "Password123"));
      }

      try {
        userInfoService.get(kitchenEmail);
      } catch (ResourceNotFoundException e) {
        userInfoService.registerKitchenStaff(
            new RegisterRequest(
                "Kitchen Name", kitchenEmail, "Password123"));
      }

      try {
        userInfoService.get(customerEmail);
      } catch (ResourceNotFoundException e) {
        userInfoService.registerCustomer(
            new RegisterRequest(
                "Customer Name", customerEmail, "Password123"));
      }
    };
  }

  @Bean
  @Order(2)
  CommandLineRunner insertMenuCategories(
      MenuCategoryRepository menuCategoryRepository
  ) {
    return args -> {
      for (int i = 0; i < menuCategories.size(); i++) {
        String name = menuCategories.get(i);
        if (menuCategoryRepository.findById((long) i + 1).isEmpty()) {
          menuCategoryRepository.save(
              new MenuCategory(null, name, (long) i));
        }
      }
    };
  }

  @Bean
  @Order(3)
  CommandLineRunner insertAllergens(
      AllergenRepository allergenRepository
  ) {
    return args -> {
      for (int i = 0; i < allergens.size(); i++) {
        String name = allergens.get(i);
        if (allergenRepository.findById((long) i + 1).isEmpty()) {
          allergenRepository.save(
              new Allergen(null, name));
        }
      }
    };
  }

  @Bean
  @Order(4)
  CommandLineRunner insertDietaryRestrictions(
      DietaryRestrictionRepository dietaryRestrictionRepository
  ) {
    return args -> {
      for (int i = 0; i < dietaryRestrictions.size(); i++) {
        String name = dietaryRestrictions.get(i);
        if (dietaryRestrictionRepository.findById((long) i + 1).isEmpty()) {
          dietaryRestrictionRepository.save(
              new DietaryRestriction(null, name));
        }
      }
    };
  }

  @Bean
  @Order(5)
  CommandLineRunner insertMenuItems(
      MenuItemRepository menuItemRepository,
      MenuCategoryRepository menuCategoryRepository,
      AllergenRepository allergenRepository,
      DietaryRestrictionRepository dietaryRestrictionRepository
  ) {
    return args -> {

      Map<String, MenuCategory> menuCategoryMap = menuCategoryRepository.findAll()
          .stream()
          .collect(Collectors.toMap(MenuCategory::getName, Function.identity()));
      Map<String, Allergen> allergenMap = allergenRepository.findAll()
          .stream()
          .collect(Collectors.toMap(Allergen::getName, Function.identity()));
      Map<String, DietaryRestriction> dietaryRestrictionMap = dietaryRestrictionRepository.findAll()
          .stream()
          .collect(Collectors.toMap(DietaryRestriction::getName, Function.identity()));

      if (menuItemRepository.findById(1L).isEmpty()) {
        MenuItem menuItem = new MenuItem();
        menuItem.setName("Margherita");
        menuItem.setDescription("Classic tomato sauce mozzarella and fresh basil");
        menuItem.setPrice(1200L);
        menuItem.setCostToCreate(600L);
        menuItem.setCalories(550L);
        menuItem.setStock(5L);
        menuItem.setMenuCategory(menuCategoryMap.get("PIZZA"));
        menuItem.setAllergens(List.of(allergenMap.get("Dairy"), allergenMap.get("Gluten")));
        menuItem.setDietaryRestrictions(List.of(dietaryRestrictionMap.get("Vegetarian")));
        menuItem.setImageUrl("/static/images/menu-item/margherita.png");
        menuItemRepository.save(menuItem);
      }

      if (menuItemRepository.findById(2L).isEmpty()) {
        MenuItem menuItem = new MenuItem();
        menuItem.setName("Pepperoni");
        menuItem.setDescription("Tomato sauce mozzarella and spicy pepperoni");
        menuItem.setPrice(1200L);
        menuItem.setCostToCreate(600L);
        menuItem.setCalories(550L);
        menuItem.setStock(5L);
        menuItem.setMenuCategory(menuCategoryMap.get("PIZZA"));
        menuItem.setAllergens(List.of(allergenMap.get("Dairy"), allergenMap.get("Gluten")));
        menuItem.setDietaryRestrictions(List.of(dietaryRestrictionMap.get("Non-Veg")));
        menuItem.setImageUrl("/static/images/menu-item/pepperoni.png");
        menuItemRepository.save(menuItem);
      }

      if (menuItemRepository.findById(3L).isEmpty()) {
        MenuItem menuItem = new MenuItem();
        menuItem.setName("BBQ Chicken");
        menuItem.setDescription("BBQ sauce topped with grilled chicken and mozzarella");
        menuItem.setPrice(1200L);
        menuItem.setCostToCreate(600L);
        menuItem.setCalories(550L);
        menuItem.setStock(5L);
        menuItem.setMenuCategory(menuCategoryMap.get("PIZZA"));
        menuItem.setAllergens(List.of(allergenMap.get("Dairy"), allergenMap.get("Gluten")));
        menuItem.setDietaryRestrictions(List.of(dietaryRestrictionMap.get("Non-Veg")));
        menuItem.setImageUrl("/static/images/menu-item/bbqchicken.png");
        menuItemRepository.save(menuItem);
      }

      if (menuItemRepository.findById(4L).isEmpty()) {
        MenuItem menuItem = new MenuItem();
        menuItem.setName("Loaded Fries");
        menuItem.setDescription("Crispy golden fries lightly salted and served hot");
        menuItem.setPrice(700L);
        menuItem.setCostToCreate(300L);
        menuItem.setCalories(250L);
        menuItem.setStock(5L);
        menuItem.setMenuCategory(menuCategoryMap.get("SIDES"));
        menuItem.setAllergens(List.of(allergenMap.get("Dairy"), allergenMap.get("Gluten")));
        menuItem.setDietaryRestrictions(List.of(dietaryRestrictionMap.get("Vegetarian")));
        menuItem.setImageUrl("/static/images/menu-item/loadedfries.png");
        menuItemRepository.save(menuItem);
      }

      if (menuItemRepository.findById(5L).isEmpty()) {
        MenuItem menuItem = new MenuItem();
        menuItem.setName("Sweet Potato Fries");
        menuItem.setDescription("Crispy golden fries lightly salted and served hot");
        menuItem.setPrice(700L);
        menuItem.setCostToCreate(300L);
        menuItem.setCalories(350L);
        menuItem.setStock(5L);
        menuItem.setMenuCategory(menuCategoryMap.get("SIDES"));
        menuItem.setAllergens(List.of(allergenMap.get("Gluten")));
        menuItem.setDietaryRestrictions(List.of(dietaryRestrictionMap.get("Vegan")));
        menuItem.setImageUrl("/static/images/menu-item/sweetpotatofries.png");
        menuItemRepository.save(menuItem);
      }

      if (menuItemRepository.findById(6L).isEmpty()) {
        MenuItem menuItem = new MenuItem();
        menuItem.setName("Lemonade");
        menuItem.setDescription("Freshly squeezed lemons to make the classic drink");
        menuItem.setPrice(300L);
        menuItem.setCostToCreate(50L);
        menuItem.setCalories(10L);
        menuItem.setStock(5L);
        menuItem.setMenuCategory(menuCategoryMap.get("DRINKS"));
        menuItem.setImageUrl("/static/images/menu-item/lemonade.png");
        menuItemRepository.save(menuItem);
      }

      if (menuItemRepository.findById(7L).isEmpty()) {
        MenuItem menuItem = new MenuItem();
        menuItem.setName("Sparkling Water");
        menuItem.setDescription("Carbonated water");
        menuItem.setPrice(300L);
        menuItem.setCostToCreate(50L);
        menuItem.setCalories(2L);
        menuItem.setStock(5L);
        menuItem.setMenuCategory(menuCategoryMap.get("DRINKS"));
        menuItem.setImageUrl("/static/images/menu-item/sparklingwater.png");
        menuItemRepository.save(menuItem);
      }

      if (menuItemRepository.findByName("Caesar Salad").isEmpty()) {
        MenuItem menuItem = new MenuItem();
        menuItem.setName("Caesar Salad");
        menuItem.setDescription("Low calorie, filling salad");
        menuItem.setPrice(500L);
        menuItem.setCostToCreate(50L);
        menuItem.setCalories(125L);
        menuItem.setStock(5L);
        menuItem.setMenuCategory(menuCategoryMap.get("SALADS"));
        menuItem.setAllergens(List.of(allergenMap.get("Gluten")));
        menuItem.setDietaryRestrictions(List.of(dietaryRestrictionMap.get("Vegan")));
        menuItem.setImageUrl("/images/menu-item/caesarsalad.png");
        menuItemRepository.save(menuItem);
      }

      if (menuItemRepository.findByName("Bread Sticks").isEmpty()) {
        MenuItem menuItem = new MenuItem();
        menuItem.setName("Bread Sticks");
        menuItem.setDescription("The perfect crunch");
        menuItem.setPrice(100L);
        menuItem.setCostToCreate(50L);
        menuItem.setCalories(200L);
        menuItem.setStock(5L);
        menuItem.setMenuCategory(menuCategoryMap.get("STARTERS"));
        menuItem.setAllergens(List.of(allergenMap.get("Gluten")));
        menuItem.setDietaryRestrictions(List.of(dietaryRestrictionMap.get("Vegan")));
        menuItem.setImageUrl("/images/menu-item/breadsticks.png");
        menuItemRepository.save(menuItem);
      }

      if (menuItemRepository.findByName("Toffee Pudding").isEmpty()) {
        MenuItem menuItem = new MenuItem();
        menuItem.setName("Toffee Pudding");
        menuItem.setDescription("Soft, spongy cake covered in hot toffee");
        menuItem.setPrice(800L);
        menuItem.setCostToCreate(50L);
        menuItem.setCalories(500L);
        menuItem.setStock(5L);
        menuItem.setMenuCategory(menuCategoryMap.get("DESSERTS"));
        menuItem.setAllergens(List.of(allergenMap.get("Gluten")));
        menuItem.setDietaryRestrictions(List.of(dietaryRestrictionMap.get("Vegan")));
        menuItem.setImageUrl("/images/menu-item/toffeepudding.png");
        menuItemRepository.save(menuItem);
      }
    };
  }
}
