package com.teamproject8.backend.controller;

import com.teamproject8.backend.models.MenuCategory;
import com.teamproject8.backend.repository.MenuCategoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

@RestController
@RequestMapping("/menu-category")
public class MenuCategoryController {

  @Autowired
  private MenuCategoryRepository menuCategoryRepository;
  
  @PostMapping
  public MenuCategory addMenuCategory(@RequestBody MenuCategory category) {
    return menuCategoryRepository.save(category);
  }
  
  @GetMapping
  public Iterable<MenuCategory> getMenuCategories() {
    return menuCategoryRepository.findAll();
  }
}
