package com.teamproject8.backend.controller;

import com.teamproject8.backend.repository.UserInfoRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * API endpoints controller for user operations.
 */
@RestController
@RequestMapping("/user")
public class UserController {

  private final UserInfoRepository userInfoRepository;

  /**
   * Construct controller with injected dependencies.
   *
   * @param userInfoRepository UserInfoRepository dependency.
   */
  public UserController(
      UserInfoRepository userInfoRepository
  ) {
    this.userInfoRepository = userInfoRepository;
  }

  /**
   * Endpoint to delete users.
   *
   * @param id ID of user.
   * @return No content.
   */
  @DeleteMapping("/{id}")
  public ResponseEntity<Void> delete(@PathVariable Long id) {
    userInfoRepository.deleteById(id);
    return ResponseEntity.noContent().build();
  }
}
