package com.teamproject8.backend.repository;

import com.teamproject8.backend.models.OrderMenuItem;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;


/**
 * JPA repository for OrderMenuItem.
 */
@Repository
public interface OrderMenuItemRepository
    extends JpaRepository<OrderMenuItem, Long>, JpaSpecificationExecutor<OrderMenuItem> {
  /**
   * This method allows you to search the repository for an OMI matching both an orderId and
   * MenuItemId.
   *
   * @param orderId The Id of the Order you are searching for.
   * @param menuItemId The Id of the MenuItem you are searching for.
   * @return An omi with both the correct Order and MenuItem.
   */
  Optional<OrderMenuItem> findByOrderIdAndMenuItemId(Long orderId, Long menuItemId);
}
