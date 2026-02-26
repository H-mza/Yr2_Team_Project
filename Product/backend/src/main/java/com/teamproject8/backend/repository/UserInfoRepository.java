package com.teamproject8.backend.repository;

import com.teamproject8.backend.models.UserInfo;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

/**
 * JPA repository for UserInfo.
 */
@Repository
public interface UserInfoRepository
    extends JpaRepository<UserInfo, Long>, JpaSpecificationExecutor<UserInfo> {
  Optional<UserInfo> findByEmail(String email);
}
