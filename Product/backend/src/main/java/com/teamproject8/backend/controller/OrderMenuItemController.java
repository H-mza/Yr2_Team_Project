package com.teamproject8.backend.controller;

import com.teamproject8.backend.dto.OrderMenuItemDto;
import com.teamproject8.backend.mapper.OrderMenuItemMapper;
import com.teamproject8.backend.models.OrderMenuItem;
import com.teamproject8.backend.repository.OrderMenuItemRepository;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


/**
 * API endpoint controller for OrderMenuItem.
 */
@RestController
@RequestMapping("/order-menu-item")
public class OrderMenuItemController {

  private OrderMenuItemRepository orderMenuItemRepository;
  private OrderMenuItemMapper omiMapper;

  /**
   * Construct controller with injected dependency.
   *
   * @param orderMenuItemRepository OrderMenuItemRepository dependency.
   */
  public OrderMenuItemController(OrderMenuItemRepository orderMenuItemRepository,
      OrderMenuItemMapper omiMapper) {
    this.orderMenuItemRepository = orderMenuItemRepository;
    this.omiMapper = omiMapper;
  }

  /**
   * This is the endpoint used to update the note attached to an OrderMenuItem.
   *
   * @param id This is the id of the OrderMenuItem being updated.
   * @param params This contains the new String for the attribute to be updated to.
   * @return Response Status.
   */
  @PatchMapping("/{id}/customisation")
  public ResponseEntity<OrderMenuItemDto> updateCustomisation(@PathVariable Long id,
      @RequestBody Map<String, String> params) {
    OrderMenuItem omi = orderMenuItemRepository.findById(id).orElseThrow();
    String customisation = params.get("customisation");
    try {
      omi.setCustomisation(customisation);
      OrderMenuItem saved = orderMenuItemRepository.save(omi);
      return ResponseEntity.ok(omiMapper.toDto(saved));
    } catch (IllegalArgumentException e) {
      return ResponseEntity.badRequest().build();
    }
  }

  /**
   * This is the endpoint used to retrieve the note attached to an OrderMenuItem.
   *
   * @param id This is the id of the OrderMenuItem being retrieved
   * @return Response Status.
   */
  @GetMapping("/{id}/customisation")
  public ResponseEntity<String> getCustomisation(@PathVariable Long id) {
    return orderMenuItemRepository.findById(id)
        .map(orderMenuItem -> ResponseEntity.ok(orderMenuItem.getCustomisation()))
        .orElse(ResponseEntity.notFound().build());
  }


}
