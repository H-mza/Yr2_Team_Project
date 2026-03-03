package com.teamproject8.backend.mapper;

import com.teamproject8.backend.dto.CustomerDto;
import com.teamproject8.backend.dto.StaffDto;
import com.teamproject8.backend.dto.UserInfoDto;
import com.teamproject8.backend.models.Customer;
import com.teamproject8.backend.models.Staff;
import com.teamproject8.backend.models.UserInfo;
import org.springframework.stereotype.Component;

/**
 * Maps UserInfo to either Customer or Waiter depending on roles.
 */
@Component
public class UserInfoMapper {

  private final CustomerMapper customerMapper;
  private final StaffMapper staffMapper;

  /**
   * Construct with mapper dependencies.
   *
   * @param customerMapper CustomerMapper.
   * @param staffMapper StaffMapper.
   */
  public UserInfoMapper(
      CustomerMapper customerMapper,
      StaffMapper staffMapper
  ) {
    this.customerMapper = customerMapper;
    this.staffMapper = staffMapper;
  }

  /**
   * UserInfo to UserInfoDto overload for Customer.
   *
   * @param customer Customer.
   * @return CustomerDto.
   */
  public CustomerDto toDto(Customer customer) {
    return customerMapper.toDto(customer);
  }

  /**
   * UserInfo to UserInfoDto overload for Staff.
   *
   * @param staff Staff.
   * @return StaffDto.
   */
  public StaffDto toDto(Staff staff) {
    return staffMapper.toDto(staff);
  }

  /**
   * UserInfo to UserInfoDto mapper.
   *
   * @param userInfo UserInfo.
   * @return UserInfoDto.
   */
  public UserInfoDto toDto(UserInfo userInfo) {
    if (userInfo instanceof Customer) {
      return toDto((Customer) userInfo);
    } else if (userInfo instanceof Staff) {
      return toDto((Staff) userInfo);
    } else {
      throw new IllegalArgumentException("Illegal user type: " + userInfo.getClass());
    }
  }
}
