package com.teamproject8.backend.mapper;

import com.teamproject8.backend.dto.UserInfoDto;
import com.teamproject8.backend.models.UserInfo;

/**
 * Mapper interface for UserInfo subclasses.
 */
public interface UserInfoMapperInterface<T extends UserInfoDto> {
  T map(UserInfo userInfo);
}
