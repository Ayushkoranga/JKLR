package org.bisag.JKRevenue.security.jwt;

import java.util.Collection;
import java.util.Date;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import javax.crypto.SecretKey;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;

import org.bisag.JKRevenue.repository.TokenBlacklistRepository;
import org.bisag.JKRevenue.security.services.UserDetailsImpl;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseCookie;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Component;
import org.springframework.web.util.WebUtils;

import io.jsonwebtoken.*;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

@Component
public class JwtUtils {
  private static final Logger logger = LoggerFactory.getLogger(JwtUtils.class);

  @Value("${jkt.app.jwtSecret}")
  private String jwtSecret;

  @Value("${jkt.app.jwtExpirationMs}")
  private int jwtExpirationMs;

  @Value("${jkt.app.jwtCookieName}")
  private String jwtCookie;

  @Autowired
  private TokenBlacklistRepository tokenBlacklistRepository;

  public String getJwtFromCookies(HttpServletRequest request) {
    Cookie cookie = WebUtils.getCookie(request, jwtCookie);
    if (cookie != null) {
      return cookie.getValue();
    } else {
      return null;
    }
  }

  public String extractJwtToken(HttpServletRequest request) {
    if (request.getHeader("Authorization") != null) {
      return request.getHeader("Authorization").substring("Bearer ".length());
    }
    return null;
  }

  public ResponseCookie generateJwtCookie(UserDetailsImpl userPrincipal) {
    // Based on username
    // String jwt = generateTokenFromUsername(userPrincipal.getUsername(),
    // userPrincipal.getAuthorities());
    // ResponseCookie cookie = ResponseCookie.from(jwtCookie,
    // jwt).path("/").maxAge(24 * 60 * 60).httpOnly(true)
    // .secure(true).sameSite("strict").build();

    // SS-POINT-01 (hide actual username) - SKY - 12 August 2025
    String jwt = generateTokenFromUuid(userPrincipal.getUuid(), userPrincipal.getAuthorities());
    ResponseCookie cookie = ResponseCookie.from(jwtCookie, jwt).path("/").maxAge(24 * 60 * 60).httpOnly(true)
        .secure(true).sameSite("strict").build();
    return cookie;
  }

  @SuppressWarnings("null")
  public ResponseCookie getCleanJwtCookie() {
    ResponseCookie cookie = ResponseCookie.from(jwtCookie, null).path("/").httpOnly(true).secure(true)
        .sameSite("strict").build();
    return cookie;
  }

  public String getUserNameFromJwtToken(String token) {
    return Jwts.parser().verifyWith((SecretKey) key()).build()
        .parseSignedClaims(token).getPayload().getSubject();
  }

  private SecretKey key() {
    return Keys.hmacShaKeyFor(Decoders.BASE64.decode(jwtSecret));
  }

  public boolean validateJwtToken(String authToken) {
    try {
      Jwts.parser().verifyWith((SecretKey) key()).build().parseSignedClaims(authToken);
      return true;
    } catch (MalformedJwtException e) {
      logger.info("Invalid JWT token: {}", e.getMessage());
    } catch (ExpiredJwtException e) {
      logger.info("JWT token is expired: {}", e.getMessage());
    } catch (UnsupportedJwtException e) {
      logger.info("JWT token is unsupported: {}", e.getMessage());
    } catch (IllegalArgumentException e) {
      // logger.info("JWT claims string is empty: {}", e.getMessage());
    }

    return false;
  }

  public String generateTokenFromUsername(String username, Collection<? extends GrantedAuthority> roles) {
    List<String> roleNames = roles.stream()
        .map(grantedAuthority -> grantedAuthority.getAuthority()) // Extract role name (e.g., "ROLE_USER")
        .collect(Collectors.toList());

    return Jwts.builder()
        .subject(username)
        .claim("roles", roleNames)
        .issuedAt(new Date())
        .expiration(new Date((new Date()).getTime() + jwtExpirationMs))
        .signWith(key())
        .compact();
  }

  // SS-POINT-01 (hide actual username) - SKY - 12 August 2025
  public String generateTokenFromUuid(UUID uuid, Collection<? extends GrantedAuthority> roles) {
    List<String> roleNames = roles.stream()
        .map(grantedAuthority -> grantedAuthority.getAuthority())
        .collect(Collectors.toList());

    return Jwts.builder()
        .subject(uuid.toString())
        .claim("roles", roleNames)
        .issuedAt(new Date())
        .expiration(new Date((new Date()).getTime() + jwtExpirationMs))
        .signWith(key())
        .compact();
  }

  // Generate secure SSO code with PKCE binding
  public String generateSsoCode(String clientId, String userUuid, String state, String codeChallenge) {
    return Jwts.builder()
        .subject(userUuid)
        .claim("client_id", clientId)
        .claim("state", state)
        .claim("purpose", "sso_code")
        .claim("code_challenge", codeChallenge)
        .issuedAt(new Date())
        .expiration(new Date(System.currentTimeMillis() + 5 * 60 * 1000L)) // 5 minutes
        .signWith(key())
        .compact();
  }

  public Claims validateSsoCodeWithPKCE(String ssoCode, String codeVerifier) throws Exception {

    // Check blacklist first — before any parsing
    if (tokenBlacklistRepository.isTokenBlacklisted(ssoCode)) {
      throw new RuntimeException("Blacklisted");
    }

    try {
      Claims claims = Jwts.parser()
          .verifyWith((SecretKey) key())
          .build()
          .parseSignedClaims(ssoCode)
          .getPayload();

      if (!"sso_code".equals(claims.get("purpose"))) {
        throw new RuntimeException("Invalid token purpose");
      }

      String storedChallenge = claims.get("code_challenge", String.class);
      if (storedChallenge == null || storedChallenge.isBlank()) {
        throw new RuntimeException("Invalid token purpose");
      }

      String computedChallenge = generateCodeChallenge(codeVerifier);
      if (!storedChallenge.equals(computedChallenge)) {
        throw new RuntimeException("PKCE verification failed");
      }

      return claims;

    } catch (ExpiredJwtException e) {
      throw new RuntimeException("Expired");
    } catch (JwtException e) {
      // Covers MalformedJwtException, SignatureException, UnsupportedJwtException
      throw new RuntimeException("Invalid");
    }
    // ✅ RuntimeException (Blacklisted, PKCE failed) propagates naturally — not
    // caught
  }

  // Helper: Generate S256 code_challenge
  private String generateCodeChallenge(String codeVerifier) throws Exception {
    java.security.MessageDigest digest = java.security.MessageDigest.getInstance("SHA-256");
    byte[] hash = digest.digest(codeVerifier.getBytes(java.nio.charset.StandardCharsets.UTF_8));
    return java.util.Base64.getUrlEncoder().withoutPadding().encodeToString(hash);
  }

}
