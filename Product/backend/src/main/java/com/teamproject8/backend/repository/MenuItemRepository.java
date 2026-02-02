package com.teamproject8.backend.repository;

import com.teamproject8.backend.models.MenuItem;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

/**
 * CRUD repository for MenuItem.
 */
@Repository
public interface MenuItemRepository extends CrudRepository<MenuItem, Long> {
}
