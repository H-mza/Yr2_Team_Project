package com.teamproject8.backend.controller;

import com.teamproject8.backend.repository.OrderMenuItemRepository;
import org.springframework.web.bind.annotation.RestController;


/**
 * API endpoint controller for OrderMenuItem.
 */
@RestController
public class OrderMenuItemController {

  private OrderMenuItemRepository orderMenuItemRepository;

  /**
   * Construct controller with injected dependancy.
   *
   * @param orderMenuItemRepository OrderMenuItemRepository dependency.
   */
  public OrderMenuItemController(OrderMenuItemRepository orderMenuItemRepository) {
    this.orderMenuItemRepository = orderMenuItemRepository;
  }

}
