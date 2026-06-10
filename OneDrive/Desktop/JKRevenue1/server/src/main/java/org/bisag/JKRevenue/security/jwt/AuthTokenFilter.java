package org.bisag.JKRevenue.security.jwt;

import java.io.IOException;
import java.util.UUID;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.bisag.JKRevenue.repository.TokenBlacklistRepository;
import org.bisag.JKRevenue.repository.UserRepository;
import org.bisag.JKRevenue.security.services.UserDetailsImpl;
import org.bisag.JKRevenue.security.services.UserDetailsServiceImpl;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.web.filter.OncePerRequestFilter;

public class AuthTokenFilter extends OncePerRequestFilter {

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserDetailsServiceImpl userDetailsService;

    @Autowired
    private TokenBlacklistRepository tokenBlacklistRepository;

    private static final Logger logger = LoggerFactory.getLogger(AuthTokenFilter.class);

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        try {
            String jwt = jwtUtils.extractJwtToken(request);

            // 1️⃣ Skip authentication for missing token (public endpoints)
            if (jwt == null) {
                filterChain.doFilter(request, response);
                return;
            }

            // 2️⃣ Check if token is blacklisted
            if (tokenBlacklistRepository.isTokenBlacklisted(jwt)) {
                logger.warn("Rejected blacklisted token");
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.getWriter().write("Token is blacklisted");
                return;
            }

            // 3️⃣ Validate token
            if (!jwtUtils.validateJwtToken(jwt)) {
                logger.warn("Invalid or expired JWT");
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.getWriter().write("Invalid or expired token");
                return;
            }

            // 4️⃣ Get username (UUID in your case)
            String usernameOrUuid = jwtUtils.getUserNameFromJwtToken(jwt);
            var userOpt = userRepository.findByUuid(UUID.fromString(usernameOrUuid));

            if (userOpt.isEmpty()) {
                logger.warn("User not found for token");
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.getWriter().write("Invalid token: user not found");
                return;
            }

            String actualUsername = userOpt.get().getUsername();

            // 5️⃣ Load user details and set authentication
            UserDetails userDetails = userDetailsService.loadUserByUsername(actualUsername);

            UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(userDetails,
                    null, userDetails.getAuthorities());

            authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
            SecurityContextHolder.getContext().setAuthentication(authentication);

            // Client header binding (ONLY for integration (jkrevenue+ and NGDRS) APIs)
            if (isIntegrationApi(request)) {
                if (!validateClientHeaders(request, (UserDetailsImpl) userDetails, response)) {
                    return;
                }
            }

        } catch (Exception e) {
            logger.info("JWT authentication failed: {}", e.getMessage());
            reject(response, HttpServletResponse.SC_UNAUTHORIZED, "AUTHENTICATION_ERROR");
            return; // 🚫 Important: Stop filter chain here
        }

        // ✅ Only reach here if everything passed successfully
        filterChain.doFilter(request, response);
    }

    private boolean isIntegrationApi(HttpServletRequest request) {
        String path = request.getRequestURI();
        return path.startsWith("/api/v1/jkrp")
                || path.startsWith("/api/v1/ngdrs")
                || path.startsWith("/api/v1/bhunaksha");
    }

    private boolean validateClientHeaders(
            HttpServletRequest request,
            UserDetailsImpl user,
            HttpServletResponse response) throws IOException {

        String clientType = request.getHeader("X-Client-Type");
        String clientKey = request.getHeader("X-Client-Key");

        // Null OR blank check
        if (isBlank(clientType) || isBlank(clientKey)) {
            reject(response, HttpServletResponse.SC_FORBIDDEN, "MISSING_CLIENT_HEADERS");
            return false;
        }

        // Client type enforcement (STRICT)
        if (!"web".equalsIgnoreCase(clientType.trim())) {
            reject(response, HttpServletResponse.SC_FORBIDDEN, "INVALID_CLIENT_TYPE");
            return false;
        }

        // UUID format validation
        UUID clientUuid = UUID.fromString(clientKey.trim());

        // User ↔ client binding check
        if (!user.getUuid().equals(clientUuid)) {
            reject(response, HttpServletResponse.SC_FORBIDDEN, "CLIENT_ID_MISMATCH");
            return false;
        }

        return true;
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private void reject(HttpServletResponse response, int status, String message)
            throws IOException {
        response.setStatus(status);
        response.getWriter().write(message);
    }

}
