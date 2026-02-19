package com.teamproject8.backend.repository;

import com.teamproject8.backend.models.OrderMenuItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;


/**
 * JPA repository for OrderMenuItem.
 */
@Repository
public interface OrderMenuItemRepository
    extends JpaRepository<OrderMenuItem, Long>, JpaSpecificationExecutor<OrderMenuItem> {

}
