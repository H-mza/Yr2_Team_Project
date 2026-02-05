package com.teamproject8.backend.controller;

import com.teamproject8.backend.models.MenuCategory;
import com.teamproject8.backend.repository.MenuCategoryRepository;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

@RestController
@RequestMapping("/menu-category")
public class MenuCategoryController {

  @Autowired
  private MenuCategoryRepository menuCategoryRepository;

  public MenuCategoryController(MenuCategoryRepository menuCategoryRepository) {
    this.menuCategoryRepository = menuCategoryRepository;
  }
  
  @PostMapping
  public ResponseEntity<MenuCategory> create(@RequestBody MenuCategory menuCategory) {
    return ResponseEntity.ok(menuCategoryRepository.save(menuCategory));
  }
  
  @GetMapping
  public ResponseEntity<List<MenuCategory>> getAll() {
    return ResponseEntity.ok((List<MenuCategory>) menuCategoryRepository.findAll());
  }
  
  @PutMapping("/{id}")
  public ResponseEntity<MenuCategory> update(
      @PathVariable Long id,
      @RequestBody MenuCategory menuCategory) {

    MenuCategory existing =
        menuCategoryRepository.findById(id).orElseThrow();

    existing.setName(menuCategory.getName());

    return ResponseEntity.ok(menuCategoryRepository.save(existing));
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> delete(@PathVariable Long id) {
    menuCategoryRepository.deleteById(id);
    return ResponseEntity.noContent().build();
  }
}
