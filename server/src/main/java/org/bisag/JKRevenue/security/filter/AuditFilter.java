package org.bisag.JKRevenue.security.filter;

import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.bisag.JKRevenue.models.AuditLog;
import org.bisag.JKRevenue.repository.AuditLogRepository;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetails;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class AuditFilter extends OncePerRequestFilter {

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final AuditLogRepository auditRepository;

    public AuditFilter(AuditLogRepository auditRepository) {
        this.auditRepository = auditRepository;
    }

    @SuppressWarnings("null")
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String requestURI = request.getRequestURI();
        String method = request.getMethod();
        long startTime = System.currentTimeMillis();
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        try {
            filterChain.doFilter(request, response);
            long endTime = System.currentTimeMillis();
            long executionTime = endTime - startTime;

            if (auth != null
                    && !requestURI.contains(".")
                    && !requestURI.contains("/keys")
                    && !requestURI.contains("/getCaptcha")
                    && !requestURI.contains("/sessionvalue")
                    && !auth.getName().toString().equals("superadmin@gmail.com")) {

                String sessionId = ((WebAuthenticationDetails) auth.getDetails()).getSessionId();

                Map<String, String> actionData = new LinkedHashMap<>();
                actionData.put("Method", method);
                actionData.put("TimeStamp",
                        LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss.SSS")));
                actionData.put("URI", requestURI);
                actionData.put("UriStatus", "Request completed with status: " + response.getStatus()
                        + ", execution time: " + executionTime + "ms");

                String jsonLogData = objectMapper.writeValueAsString(actionData);

                // Optional<AuditLog> existingAuditLogOpt = auditRepository.findBySessionID(sessionId);

                // if (existingAuditLogOpt.isPresent()) {
                //     // If session exists, update the logs
                //     AuditLog existingAuditLog = existingAuditLogOpt.get();
                //     String existingDetails = existingAuditLog.getLogs();
                //     String updatedDetails = existingDetails.replace("]", "") + "," + jsonLogData;
                //     existingAuditLog.setLogs(updatedDetails + "]");

                //     auditRepository.save(existingAuditLog);
                // } else {
                //     // If session doesn't exist, create a new audit log
                //     AuditLog auditLog = new AuditLog();
                //     auditLog.setUsername(auth.getName());
                //     auditLog.setAuthenticated(auth.isAuthenticated());
                //     auditLog.setRole(auth.getAuthorities().stream()
                //             .map(GrantedAuthority::getAuthority)
                //             .collect(Collectors.joining(", ")));
                //     auditLog.setSessionID(sessionId);
                //     auditLog.setLogs("[" + jsonLogData + "]");

                //     auditRepository.save(auditLog);
                // }
            }
        } catch (Exception e) {
            throw e; // Rethrow exception for further handling or logging
        }
    }
}
