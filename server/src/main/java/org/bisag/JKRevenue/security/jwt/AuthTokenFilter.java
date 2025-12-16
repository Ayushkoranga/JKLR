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

        } catch (Exception e) {
            logger.error("JWT authentication failed: {}", e.getMessage());
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write("Authentication error");
            return; // 🚫 Important: Stop filter chain here
        }

        // ✅ Only reach here if everything passed successfully
        filterChain.doFilter(request, response);
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) throws ServletException {
        String path = request.getServletPath();
        return path.startsWith("/api/auth/") // login, register, refresh, etc.
                || path.equals("/gis/")
                || path.startsWith("/files/")
                || path.startsWith("/api/v1/createNotification")
                || path.startsWith("/api/file/v1/")
                || path.startsWith("/api/analytics/");
    }

}
