package com.teamproject8.backend.service;

import com.teamproject8.backend.models.UserInfo;
import com.teamproject8.backend.repository.UserInfoRepository;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * Service for performing operations on UserInfo repository.
 */
@Service
public class UserInfoService {

  private final UserInfoRepository repository;
  private final PasswordEncoder passwordEncoder;

  public UserInfoService(UserInfoRepository repository, PasswordEncoder passwordEncoder) {
    this.repository = repository;
    this.passwordEncoder = passwordEncoder;
  }

  /**
   * Adds a new user to the database with hashed password.
   *
   * @param user the user to add
   */
  public void addUser(UserInfo user) {
    user.setPassword(passwordEncoder.encode(user.getPassword()));
    repository.save(user);
  }

  /**
   * Retrieves a user by their email.
   *
   * @param email the email of the user
   * @return the UserInfo object
   * @throws UsernameNotFoundException if no user exists with the given email
   */
  public UserInfo getUserByEmail(String email) {
    return repository.findByEmail(email)
        .orElseThrow(() -> new UsernameNotFoundException("User not found"));
  }
}
