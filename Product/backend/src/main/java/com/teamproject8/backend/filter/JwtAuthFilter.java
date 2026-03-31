package com.teamproject8.backend.filter;

import com.teamproject8.backend.service.JwtService;
import com.teamproject8.backend.service.UserInfoService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * JWT authentication filter that intercepts each request, extracts and validates the JWT token, and
 * sets the security context if the token is valid.
 */
@Component
public class JwtAuthFilter extends OncePerRequestFilter {

  private final JwtService jwtService;
  private final UserDetailsService userDetailsService;
  private final UserInfoService userInfoService;

  /**
   * Construct filter with injected dependencies.
   *
   * @param jwtService JwtService dependency.
   * @param userDetailsService UserDetailsService dependency
   * @param userInfoService UserInfoService dependency.
   */
  public JwtAuthFilter(
      JwtService jwtService,
      @Lazy UserDetailsService userDetailsService,
      UserInfoService userInfoService
  ) {
    this.jwtService = jwtService;
    this.userDetailsService = userDetailsService;
    this.userInfoService = userInfoService;
  }

  /**
   * Filter each request to validate JWT token from Authorization header. If valid, sets the
   * authentication in the SecurityContext.
   *
   * @param request The HTTP request.
   * @param response The HTTP response.
   * @param filterChain The filter chain.
   * @throws ServletException if a servlet error occurs.
   * @throws IOException if an I/O error occurs.
   */
  @Override
  protected void doFilterInternal(
      HttpServletRequest request,
      HttpServletResponse response,
      FilterChain filterChain
  ) throws ServletException, IOException {

    String authHeader = request.getHeader("Authorization");
    String token = null;
    String username = null;

    if (authHeader != null && authHeader.startsWith("Bearer ")) {
      token = authHeader.substring(7);
    } else if ("GET".equalsIgnoreCase(request.getMethod())
        && request.getRequestURI().startsWith("/notifications/subscribe")) {
      token = request.getParameter("token");
    }

    if (token != null && !token.isBlank()) {
      try {
        username = jwtService.extractUsername(token);
      } catch (Exception ignored) {
        username = null;
      }
    }

    if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
      UserDetails userDetails = userInfoService.loadUserByUsername(username);

      if (jwtService.validateToken(token, userDetails)) {
        UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
            userDetails, null, userDetails.getAuthorities());
        authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
        SecurityContextHolder.getContext().setAuthentication(authToken);
      }
    }

    filterChain.doFilter(request, response);
  }
}
