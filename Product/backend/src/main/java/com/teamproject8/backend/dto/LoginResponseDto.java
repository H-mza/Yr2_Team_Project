package com.teamproject8.backend.dto;

/**
 * DTO for login response.
 */
public class LoginResponseDto {

  private UserInfoDto userInfoDto;
  private String token;

  /**
   * Empty constructor.
   */
  public LoginResponseDto() {}

  /**
   * All args constructor.
   *
   * @param userInfoDto UserInfoDto.
   * @param token JWT token.
   */
  public LoginResponseDto(
      UserInfoDto userInfoDto,
      String token
  ) {
    this.userInfoDto = userInfoDto;
    this.token = token;
  }

  public UserInfoDto getUserInfoDto() {
    return userInfoDto;
  }

  public void setUserInfoDto(UserInfoDto userInfoDto) {
    this.userInfoDto = userInfoDto;
  }

  public String getToken() {
    return token;
  }

  public void setToken(String token) {
    this.token = token;
  }
}
