package com.teamproject8.backend.repository;

import com.teamproject8.backend.models.MenuCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

/**
 * JPA repository for MenuCategory.
 */
@Repository
public interface MenuCategoryRepository
    extends JpaRepository<MenuCategory, Long>, JpaSpecificationExecutor<MenuCategory> {
}
