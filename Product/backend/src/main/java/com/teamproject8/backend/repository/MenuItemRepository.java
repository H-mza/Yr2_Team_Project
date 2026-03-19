package com.teamproject8.backend.repository;

import com.teamproject8.backend.models.MenuItem;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

/**
 * JPA repository for MenuItem.
 */
@Repository
public interface MenuItemRepository
    extends JpaRepository<MenuItem, Long>, JpaSpecificationExecutor<MenuItem> {
  Optional<MenuItem> findByName(String name);
}
