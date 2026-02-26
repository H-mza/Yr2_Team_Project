package com.teamproject8.backend.controller;

import static java.util.stream.Collectors.toList;

import com.teamproject8.backend.dto.MenuCategoryDto;
import com.teamproject8.backend.mapper.MenuCategoryMapper;
import com.teamproject8.backend.models.MenuCategory;
import com.teamproject8.backend.repository.MenuCategoryRepository;
import java.util.List;
import org.springframework.http.ResponseEntity;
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
@RequestMapping("/menu-category")
public class MenuCategoryController {

  private final MenuCategoryRepository menuCategoryRepository;

  private final MenuCategoryMapper menuCategoryMapper;

  /**
   * Construct controller with injected dependency.
   *
   * @param menuCategoryRepository MenuCategoryRepository dependency.
   * @param menuCategoryMapper     MenuCategoryMapper dependency.
   */
  public MenuCategoryController(
      MenuCategoryRepository menuCategoryRepository,
      MenuCategoryMapper menuCategoryMapper) {
    this.menuCategoryRepository = menuCategoryRepository;
    this.menuCategoryMapper = menuCategoryMapper;
  }

  /**
   * API endpoint to add a menu category.
   *
   * @param menuCategory MenuCategory to save.
   * @return Response status.
   */
  @PostMapping
  public ResponseEntity<MenuCategoryDto> create(@RequestBody MenuCategory menuCategory) {
    return ResponseEntity.ok(menuCategoryMapper.toDto(
        menuCategoryRepository.save(menuCategory)));
  }

  /**
   * API endpoint to get menu categories.
   *
   * @return Response status.
   */
  @GetMapping
  public ResponseEntity<List<MenuCategoryDto>> getAll() {
    return ResponseEntity.ok(
        menuCategoryRepository.findAll()
            .stream()
            .map(menuCategoryMapper::toDto)
            .collect(toList())
    );
  }

  /**
   * API endpoint to update a menu category.
   *
   * @param id           ID of MenuCategory to update.
   * @param menuCategory Updated menu category.
   * @return Response status.
   */
  @PutMapping("/{id}")
  public ResponseEntity<MenuCategoryDto> update(
      @PathVariable Long id,
      @RequestBody MenuCategory menuCategory) {

    MenuCategory existing =
        menuCategoryRepository.findById(id).orElseThrow();

    existing.setName(menuCategory.getName());

    return ResponseEntity.ok(menuCategoryMapper.toDto(
        menuCategoryRepository.save(existing)));
  }

  /**
   * API endpoint to delete a menu category.
   *
   * @param id ID of MenuCategory to delete.
   * @return Response status.
   */
  @DeleteMapping("/{id}")
  public ResponseEntity<Void> delete(@PathVariable Long id) {
    menuCategoryRepository.deleteById(id);
    return ResponseEntity.noContent().build();
  }
}
