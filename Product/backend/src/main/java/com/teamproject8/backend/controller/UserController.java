package com.teamproject8.backend.controller;

import com.teamproject8.backend.models.AuthRequest;
import com.teamproject8.backend.models.UserInfo;
import com.teamproject8.backend.service.JwtService;
import com.teamproject8.backend.service.UserInfoService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * API endpoints controller for authentication.
 */
@RestController
@RequestMapping("/auth")
public class UserController {

  private final UserInfoService userInfoService;
  private final JwtService jwtService;
  private final AuthenticationManager authenticationManager;

  /**
   * Construct controller with injected dependencies
   *
   * @param userInfoService UserInfoService dependency.
   * @param jwtService JwtService dependency.
   * @param authenticationManager AuthenticationManager dependency.
   */
  public UserController(
      UserInfoService userInfoService,
      JwtService jwtService,
      AuthenticationManager authenticationManager)
  {
    this.userInfoService = userInfoService;
    this.jwtService = jwtService;
    this.authenticationManager = authenticationManager;
  }

  /**
   * Add new user to database.
   *
   * @param userInfo User details.
   * @return Response status.
   */
  @PostMapping("/register")
  public String registerUser(@RequestBody UserInfo userInfo) {
    // TODO: Create new user
    return null;
  }

  /**
   * Get session token from existing user details.
   *
   * @param authRequest Authentication information.
   * @return Response status.
   */
  @PostMapping("/login")
  public String loginUser(@RequestBody AuthRequest authRequest) {
    // TODO: Validate login details and generate token
    return null;
  }
}
