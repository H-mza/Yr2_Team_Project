package com.teamproject8.backend.controller;

import com.teamproject8.backend.dto.OrderMenuItemDto;
import com.teamproject8.backend.mapper.OrderMenuItemMapper;
import com.teamproject8.backend.service.OrderMenuItemService;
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

  private final OrderMenuItemMapper orderMenuItemMapper;
  private final OrderMenuItemService orderMenuItemService;

  /**
   * Construct controller with injected dependencies.
   *
   * @param orderMenuItemService OrderMenuItemService dependency.
   * @param orderMenuItemMapper OrderMenuItemMapper dependency.
   */
  public OrderMenuItemController(
      OrderMenuItemService orderMenuItemService,
      OrderMenuItemMapper orderMenuItemMapper
  ) {
    this.orderMenuItemMapper = orderMenuItemMapper;
    this.orderMenuItemService = orderMenuItemService;
  }

  /**
   * This is the endpoint used to update the note attached to an OrderMenuItem.
   *
   * @param id This is the id of the OrderMenuItem being updated.
   * @param params This contains the new String for the attribute to be updated to.
   * @return Response Status.
   */
  @PatchMapping("/{id}/customisation")
  public ResponseEntity<OrderMenuItemDto> updateCustomisation(
      @PathVariable Long id,
      @RequestBody Map<String, String> params
  ) {
    String customisation = params.get("customisation");
    return ResponseEntity.ok(orderMenuItemMapper.toDto(
        orderMenuItemService.updateCustomisation(id, customisation)));
  }

  /**
   * This is the endpoint used to retrieve the note attached to an OrderMenuItem.
   *
   * @param id This is the id of the OrderMenuItem being retrieved
   * @return Response Status.
   */
  @GetMapping("/{id}/customisation")
  public ResponseEntity<String> getCustomisation(@PathVariable Long id) {
    return ResponseEntity.ok(
        orderMenuItemService.getCustomisation(id));
  }
}
