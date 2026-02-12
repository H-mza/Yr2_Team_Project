package com.teamproject8.backend.service;

import com.teamproject8.backend.filter.MenuFilter;
import com.teamproject8.backend.models.MenuItem;
import com.teamproject8.backend.repository.MenuItemRepository;
import com.teamproject8.backend.specifications.MenuItemSpecifications;
import java.util.List;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;


/**
 * This is the service class which handles retrieving menu items using a filter.
 */
@Service
public class MenuService {
  private final MenuItemRepository repository;

  /**
   * This is the constructor for MenuService, it initialises the object with a repository.
   *
   * @param repository this is the repository the MenuService will search in.
   */
  public MenuService(MenuItemRepository repository) {
    this.repository = repository;
  }

  /**
   * This is the method which returns a list of all the menu items which fit a given filter.
   *
   * @param filter this is a MenuFilter object which contains information about which filters should
   *        be applied.
   * @return a list of all the menu items which fit a given filter.
   */
  public List<MenuItem> getMenuItems(MenuFilter filter) {
    Specification<MenuItem> spec =
        Specification.where(MenuItemSpecifications.hasCategory(filter.getCategoryIds()))
            .and(MenuItemSpecifications.hasAllergen(filter.getAllergenIds()))
            .and(MenuItemSpecifications.hasDietaryRestriction(filter.getRestrictionIds()));
    return repository.findAll(spec);
  }

}
