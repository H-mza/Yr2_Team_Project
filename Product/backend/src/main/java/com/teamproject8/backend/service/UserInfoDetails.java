package com.teamproject8.backend.service;

import com.teamproject8.backend.models.UserInfo;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

/**
 * Converts UserInfo into a format Spring Security understands.
 */
public class UserInfoDetails implements UserDetails {

  private final String email;
  private final String password;
  private final List<GrantedAuthority> authorities;

  /**
   * Constructs UserInfoDetails from a UserInfo entity.
   *
   * @param userInfo the user entity containing authentication data
   */
  public UserInfoDetails(UserInfo userInfo) {
    this.email = userInfo.getEmail();
    this.password = userInfo.getPassword();
    this.authorities = Stream.of(userInfo.getRoles().split(","))
        .map(SimpleGrantedAuthority::new)
        .collect(Collectors.toList());
  }

  @Override
  public Collection<? extends GrantedAuthority> getAuthorities() {
    return authorities;
  }

  @Override
  public String getPassword() {
    return password;
  }

  @Override
  public String getUsername() {
    return email;
  }

  @Override
  public boolean isAccountNonExpired() {
    return true;
  }

  @Override
  public boolean isAccountNonLocked() {
    return true;
  }

  @Override
  public boolean isCredentialsNonExpired() {
    return true;
  }

  @Override
  public boolean isEnabled() {
    return true;
  }
}
