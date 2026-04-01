package com.teamproject8.backend.controller;

import com.teamproject8.backend.dto.MenuCategoryDto;
import com.teamproject8.backend.mapper.MenuCategoryMapper;
import com.teamproject8.backend.service.MenuCategoryService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * API endpoint controller for MenuCategory.
 */
@RestController
@RequestMapping("/api/menu-category")
@Validated
public class MenuCategoryController {

  private final MenuCategoryService menuCategoryService;
  private final MenuCategoryMapper menuCategoryMapper;

  /**
   * Construct controller with injected dependency.
   *
   * @param menuCategoryMapper MenuCategoryMapper dependency.
   * @param menuCategoryService MenuCategoryService dependency.
   */
  public MenuCategoryController(
      MenuCategoryService menuCategoryService,
      MenuCategoryMapper menuCategoryMapper
  ) {
    this.menuCategoryService = menuCategoryService;
    this.menuCategoryMapper = menuCategoryMapper;
  }

  /**
   * API endpoint to add a menu category.
   *
   * @param menuCategory MenuCategory to save.
   * @return Response status.
   */
  @PostMapping
  public ResponseEntity<MenuCategoryDto> create(
      @RequestBody MenuCategoryDto menuCategory
  ) {
    return ResponseEntity.ok(menuCategoryMapper.toDto(
        menuCategoryService.add(menuCategoryMapper.toMenuCategory(menuCategory))));
  }

  /**
   * API endpoint to get menu categories.
   *
   * @return Response status.
   */
  @GetMapping
  public ResponseEntity<List<MenuCategoryDto>> getAll() {
    return ResponseEntity.ok(
        menuCategoryService.getAll()
            .stream()
            .map(menuCategoryMapper::toDto)
            .toList()
    );
  }

  /**
   * API endpoint to get a menu category by ID.
   *
   * @param id ID of MenuCategory to get.
   * @return Response status.
   */
  @GetMapping("/{id}")
  public ResponseEntity<MenuCategoryDto> get(@PathVariable Long id) {
    return ResponseEntity.ok(menuCategoryMapper.toDto(
        menuCategoryService.get(id)));
  }

  /**
   * API endpoint to update a menu category.
   *
   * @param id ID of MenuCategory to update.
   * @param menuCategory Updated menu category.
   * @return Response status.
   */
  @PutMapping("/{id}")
  public ResponseEntity<MenuCategoryDto> update(
      @PathVariable Long id,
      @Valid @RequestBody MenuCategoryDto menuCategory
  ) {
    return ResponseEntity.ok(menuCategoryMapper.toDto(
        menuCategoryService.update(id, menuCategory)));
  }

  /**
   * API endpoint to delete a menu category.
   *
   * @param id ID of MenuCategory to delete.
   * @return Response status.
   */
  @DeleteMapping("/{id}")
  public ResponseEntity<Void> delete(@PathVariable Long id) {
    menuCategoryService.delete(id);
    return ResponseEntity.noContent().build();
  }
}
