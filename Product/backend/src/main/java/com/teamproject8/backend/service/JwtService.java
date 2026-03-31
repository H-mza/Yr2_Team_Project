package com.teamproject8.backend.service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

/**
 * Service for generating and validating tokens.
 */
@Service
public class JwtService {

  private static final String SECRET = "99Vcpi2fcfi8dm1cZ9PGEWSAFTOsdf17UOZ1jA1bn80";

  private static final long EXPIRATION_SECONDS = 60 * 60;

  /**
   * Generate an auth token from email.
   *
   * @param email The email.
   * @return The token.
   */
  public String generateToken(String email) {
    email = email.toLowerCase();
    Map<String, Object> claims = new HashMap<>();
    return createToken(claims, email);
  }

  /**
   * Create a new token instance.
   *
   * @param claims Additional data.
   * @param email The email.
   * @return The token.
   */
  private String createToken(Map<String, Object> claims, String email) {
    email = email.toLowerCase();
    return Jwts.builder()
        .claims(claims)
        .subject(email)
        .issuedAt(new Date(System.currentTimeMillis()))
        .expiration(new Date(System.currentTimeMillis() + 1000 * EXPIRATION_SECONDS))
        .signWith(getSignKey())
        .compact();
  }

  /**
   * Get signing key for JWT signature.
   *
   * @return Signing key.
   */
  private Key getSignKey() {
    byte[] keyBytes = Decoders.BASE64.decode(SECRET);
    return Keys.hmacShaKeyFor(keyBytes);
  }

  /**
   * Extract username (email) from token.
   *
   * @param token The token.
   * @return The username.
   */
  public String extractUsername(String token) {
    return extractClaim(token, Claims::getSubject);
  }

  /**
   * Extract expiration time for token.
   *
   * @param token The token.
   * @return The expiration time.
   */
  public Date extractExpiration(String token) {
    return extractClaim(token, Claims::getExpiration);
  }

  /**
   * Extract claims for token.
   *
   * @param <T> Type of claim to extract.
   * @param token The token.
   * @param claimsResolver A function that extracts the values in the claims.
   * @return The extracted claim value.
   */
  public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
    final Claims claims = extractAllClaims(token);
    return claimsResolver.apply(claims);
  }

  /**
   * Extract all claims for token.
   *
   * @param token The token.
   * @return All claims values.
   */
  private Claims extractAllClaims(String token) {
    return Jwts.parser()
        .verifyWith(Keys.hmacShaKeyFor(Decoders.BASE64.decode(SECRET)))
        .build()
        .parseSignedClaims(token)
        .getPayload();
  }

  /**
   * Check if token is expired.
   *
   * @param token The token.
   * @return True if expired.
   */
  private Boolean isTokenExpired(String token) {
    return extractExpiration(token).before(new Date());
  }

  /**
   * Check if token is valid.
   *
   * @param token The token.
   * @param userDetails The UserDetails instance.
   * @return True if token is valid (and not expired).
   */
  public Boolean validateToken(String token, UserDetails userDetails) {
    final String username = extractUsername(token).toLowerCase();
    return (username.equals(userDetails.getUsername()) && !isTokenExpired(token));
  }
}
