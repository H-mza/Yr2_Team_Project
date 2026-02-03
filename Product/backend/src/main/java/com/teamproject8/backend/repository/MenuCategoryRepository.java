package com.teamproject8.backend.repository;

import com.teamproject8.backend.models.MenuCategory;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

/**
 * CRUD repository for MenuCategory.
 */
@Repository
public interface MenuCategoryRepository extends CrudRepository<MenuCategory, Long> {
}
