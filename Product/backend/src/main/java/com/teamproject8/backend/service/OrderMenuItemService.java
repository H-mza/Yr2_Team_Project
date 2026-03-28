package com.teamproject8.backend.service;

import com.teamproject8.backend.models.OrderMenuItem;
import com.teamproject8.backend.repository.OrderMenuItemRepository;
import org.springframework.data.rest.webmvc.ResourceNotFoundException;
import org.springframework.stereotype.Service;

/**
 * Service for querying and performing operations on OrderMenuItem entities.
 */
@Service
public class OrderMenuItemService {

  private final OrderMenuItemRepository orderMenuItemRepository;

  /**
   * Construct with dependencies.
   *
   * @param orderMenuItemRepository OrderMenuItemRepository dependency.
   */
  public OrderMenuItemService(
      OrderMenuItemRepository orderMenuItemRepository
  ) {
    this.orderMenuItemRepository = orderMenuItemRepository;
  }

  /**
   * Add new OrderMenuItem.
   *
   * @param orderMenuItem OrderMenuItem to add.
   * @return Saved OrderMenuItem.
   */
  public OrderMenuItem add(OrderMenuItem orderMenuItem) {
    return orderMenuItemRepository.save(orderMenuItem);
  }

  /**
   * Get OrderMenuItem by ID.
   *
   * @param id The OrderMenuItem's ID.
   * @return The OrderMenuItem.
   */
  public OrderMenuItem get(Long id) {
    return orderMenuItemRepository
        .findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("OrderMenuItem doesn't exist"));
  }

  /**
   * Get OrderMenuItem by Order ID and MenuItem ID.
   *
   * @param orderId The Order's ID.
   * @param menuItemId The MenuItem's ID.
   * @return The OrderMenuItem.
   */
  public OrderMenuItem get(Long orderId, Long menuItemId) {
    return orderMenuItemRepository
        .findByOrderIdAndMenuItemId(orderId, menuItemId)
        .orElseThrow(() -> new ResourceNotFoundException("OrderMenuItem doesn't exist"));
  }

  /**
   * Update an OrderMenuItem's attributes.
   *
   * @param id The OrderMenuItem's ID.
   * @param updatedOrderMenuItem The OrderMenuItem containing the updated attributes.
   * @return The updated OrderMenuItem.
   */
  public OrderMenuItem update(
      Long id,
      OrderMenuItem updatedOrderMenuItem
  ) {
    OrderMenuItem orderMenuItem = get(id);
    orderMenuItem.setOrder(updatedOrderMenuItem.getOrder());
    orderMenuItem.setMenuItem(updatedOrderMenuItem.getMenuItem());
    orderMenuItem.setQuantity(updatedOrderMenuItem.getQuantity());
    return orderMenuItemRepository.save(orderMenuItem);
  }

  /**
   * Delete an OrderMenuItem.
   *
   * @param orderMenuItem The OrderMenuItem to delete.
   */
  public void delete(OrderMenuItem orderMenuItem) {
    orderMenuItemRepository.deleteById(orderMenuItem.getId());
  }
}
