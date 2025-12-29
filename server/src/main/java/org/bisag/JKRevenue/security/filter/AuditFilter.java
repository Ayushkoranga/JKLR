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

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        String requestURI = request.getRequestURI();
        String method = request.getMethod();
        long startTime = System.currentTimeMillis();

        filterChain.doFilter(request, response);

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        if (auth == null
                || !auth.isAuthenticated()
                || requestURI.contains(".")
                || requestURI.contains("/keys")
                || requestURI.contains("/captcha")
                || requestURI.contains("/sessionvalue")
                || "superadmin@gmail.com".equals(auth.getName())) {
            return;
        }

        long executionTime = System.currentTimeMillis() - startTime;

        Map<String, Object> actionData = new LinkedHashMap<>();
        actionData.put("method", method);
        actionData.put("timestamp",
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss.SSS")));
        actionData.put("uri", requestURI);
        actionData.put("status", response.getStatus());
        actionData.put("executionTimeMs", executionTime);

        String jsonLogData = objectMapper.writeValueAsString(actionData);

        String username = auth.getName();
        String roles = auth.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.joining(", "));

        Optional<AuditLog> auditLogOpt = auditRepository.findByUsername(username);

        if (auditLogOpt.isPresent()) {
            AuditLog existing = auditLogOpt.get();
            String updatedLogs = existing.getLogs().replace("]", "")
                    + "," + jsonLogData + "]";
            existing.setLogs(updatedLogs);
            auditRepository.save(existing);
        } else {
            AuditLog auditLog = new AuditLog();
            auditLog.setUsername(username);
            auditLog.setAuthenticated(true);
            auditLog.setRole(roles);
            auditLog.setLogs("[" + jsonLogData + "]");
            auditRepository.save(auditLog);
        }
    }
}

