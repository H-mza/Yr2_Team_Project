package com.teamproject8.backend.mapper;

import com.teamproject8.backend.dto.StaffDto;
import com.teamproject8.backend.models.Staff;
import java.util.List;
import org.springframework.stereotype.Component;

/**
 * Mapper for Staff, StaffDto.
 */
@Component
public class StaffMapper {

  /**
   * Map Staff to StaffDto.
   *
   * @param staff Staff to map.
   * @return StaffDto.
   */
  public StaffDto toDto(Staff staff) {
    StaffDto staffDto = new StaffDto();
    staffDto.setId(staff.getId());
    staffDto.setName(staff.getName());
    staffDto.setEmail(staff.getEmail());
    staffDto.setRoles(List.of(staff.getRoles().split(",")));
    staffDto.setOnShift(staff.isOnShift());
    return staffDto;
  }

  /**
   * Map StaffDto to Staff.
   *
   * @param staffDto StaffDto to map.
   * @return Staff.
   */
  public Staff toStaff(StaffDto staffDto) {
    Staff staff = new Staff();
    staff.setId(staffDto.getId());
    staff.setName(staffDto.getName());
    staff.setEmail(staffDto.getEmail());
    staff.setPassword(null);
    staff.setOnShift(staffDto.getOnShift());
    return staff;
  }
}
