package org.bisag.JKRevenue.security.jwt;

import java.io.IOException;
import java.util.UUID;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.bisag.JKRevenue.repository.TokenBlacklistRepository;
import org.bisag.JKRevenue.repository.UserRepository;
import org.bisag.JKRevenue.security.services.UserDetailsServiceImpl;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

public class AuthTokenFilter extends OncePerRequestFilter {

    private static final Logger logger = LoggerFactory.getLogger(AuthTokenFilter.class);

    private final JwtUtils jwtUtils;
    private final UserRepository userRepository;
    private final UserDetailsServiceImpl userDetailsService;
    private final TokenBlacklistRepository tokenBlacklistRepository;

    // ✅ Constructor-based injection
    public AuthTokenFilter(JwtUtils jwtUtils,
                           UserRepository userRepository,
                           UserDetailsServiceImpl userDetailsService,
                           TokenBlacklistRepository tokenBlacklistRepository) {
        this.jwtUtils = jwtUtils;
        this.userRepository = userRepository;
        this.userDetailsService = userDetailsService;
        this.tokenBlacklistRepository = tokenBlacklistRepository;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {
        try {
            String jwt = jwtUtils.extractJwtToken(request);

            if (StringUtils.hasText(jwt)) {
                // 🔒 Reject if blacklisted
      
                if (tokenBlacklistRepository.isTokenBlacklisted(jwt)) {
                    logger.warn("Rejected blacklisted token");
                    response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                    response.getWriter().write("Token is blacklisted");
                    return;
                }

                // ✅ Validate token
                if (jwtUtils.validateJwtToken(jwt)) {
                    String uuidStr = jwtUtils.getUserNameFromJwtToken(jwt); // UUID stored as subject
                    UUID uuid = UUID.fromString(uuidStr);

                    String actualUsername = userRepository.findByUuid(uuid)
                            .map(user -> user.getUsername())
                            .orElseThrow(() -> new RuntimeException("User not found"));

                    UserDetails userDetails = userDetailsService.loadUserByUsername(actualUsername);

                    UsernamePasswordAuthenticationToken authentication =
                            new UsernamePasswordAuthenticationToken(
                                    userDetails,
                                    null,
                                    userDetails.getAuthorities());

                    authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(authentication);
                }
            }

        } catch (Exception e) {
            logger.error("Authentication error: {}", e.getMessage(), e);
        }

        filterChain.doFilter(request, response);
    }
}
