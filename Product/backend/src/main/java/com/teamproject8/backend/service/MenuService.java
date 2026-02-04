package com.teamproject8.backend.service;

import java.util.List;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import com.teamproject8.backend.filter.MenuFilter;
import com.teamproject8.backend.models.MenuItem;
import com.teamproject8.backend.repository.MenuItemRepository;
import com.teamproject8.backend.specifications.MenuItemSpecifications;

@Service
public class MenuService {
  private final MenuItemRepository repository;

  public MenuService(MenuItemRepository repository) {
    this.repository = repository;
  }

  public List<MenuItem> getMenuItems(MenuFilter filter) {
    Specification<MenuItem> spec =
        Specification.where(MenuItemSpecifications.hasCategory(filter.getCategoryIds()))
            .and(MenuItemSpecifications.hasAllergen(filter.getAllergenIds()))
            .and(MenuItemSpecifications.hasDietaryRestriction(filter.getRestrictionIds()));
    return repository.findAll(spec);
  }



}
