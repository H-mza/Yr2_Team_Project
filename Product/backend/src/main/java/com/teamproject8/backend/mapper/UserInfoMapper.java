package com.teamproject8.backend.mapper;

import com.teamproject8.backend.dto.UserInfoDto;
import com.teamproject8.backend.models.Customer;
import com.teamproject8.backend.models.UserInfo;
import com.teamproject8.backend.models.Waiter;
import org.springframework.stereotype.Component;

/**
 * Maps UserInfo to either Customer or Waiter depending on roles.
 */
@Component
public class UserInfoMapper {

  private final CustomerMapper customerMapper;
  private final WaiterMapper waiterMapper;

  /**
   * Construct with mapper dependencies.
   *
   * @param customerMapper CustomerMapper.
   * @param waiterMapper WaiterMapper.
   */
  public UserInfoMapper(
      CustomerMapper customerMapper,
      WaiterMapper waiterMapper
  ) {
    this.customerMapper = customerMapper;
    this.waiterMapper = waiterMapper;
  }

  /**
   * Map UserInfo to UserInfoDto.
   *
   * @param userInfo UserInfo to map.
   * @return UserInfoDto.
   */
  public UserInfoDto toDto(UserInfo userInfo) {
    if (userInfo instanceof Customer customer) {
      return customerMapper.toDto(customer);
    } else if (userInfo instanceof Waiter waiter) {
      return waiterMapper.toDto(waiter);
    } else {
      throw new IllegalArgumentException(
          "Illegal user type: " + userInfo.getClass());
    }
  }
}
