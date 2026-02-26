package com.teamproject8.backend.mapper;

import com.teamproject8.backend.dto.WaiterDto;
import com.teamproject8.backend.models.Waiter;
import java.util.List;
import org.springframework.stereotype.Component;

/**
 * Mapper for Waiter, WaiterDto.
 */
@Component
public class WaiterMapper {

  /**
   * Map Waiter to WaiterDto.
   *
   * @param waiter Waiter to map.
   * @return WaiterDto.
   */
  public WaiterDto toDto(Waiter waiter) {
    WaiterDto waiterDto = new WaiterDto();
    waiterDto.setId(waiter.getId());
    waiterDto.setName(waiter.getName());
    waiterDto.setEmail(waiter.getEmail());
    waiterDto.setRoles(List.of(waiter.getRoles().split(",")));
    return waiterDto;
  }

  /**
   * Map WaiterDto to Waiter.
   *
   * @param waiterDto WaiterDto to map.
   * @return Waiter.
   */
  public Waiter toWaiter(WaiterDto waiterDto) {
    Waiter waiter = new Waiter();
    waiter.setId(waiterDto.getId());
    waiter.setName(waiterDto.getName());
    waiter.setEmail(waiterDto.getEmail());
    waiter.setPassword(null);
    waiter.setRoles(String.join(",", waiterDto.getRoles()));
    waiter.setOnShift(waiterDto.getOnShift());
    return waiter;
  }
}
