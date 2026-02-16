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

  private UserInfoService service;
  private JwtService jwtService;
  private AuthenticationManager authenticationManager;

  /**
   * Add new user to database.
   *
   * @param userInfo User details.
   * @return Response status.
   */
  @PostMapping("/addNewUser")
  public String addNewUser(@RequestBody UserInfo userInfo) {
    return null;
  }

  /**
   * Get session token from existing user details.
   *
   * @param authRequest Authentication information.
   * @return Response status.
   */
  @PostMapping("/generateToken")
  public String authenticateAndGetToken(@RequestBody AuthRequest authRequest) {
    return null;
  }
}
