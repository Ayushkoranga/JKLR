package org.bisag.JKRevenue.security;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import javax.sql.DataSource;

import org.bisag.JKRevenue.repository.AuditLogRepository;
import org.bisag.JKRevenue.security.filter.AuditFilter;
import org.bisag.JKRevenue.security.jwt.AuthEntryPointJwt;
import org.bisag.JKRevenue.security.jwt.AuthTokenFilter;
import org.bisag.JKRevenue.security.services.UserDetailsServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class WebSecurityConfig {

  private static final String[] PUBLIC_URLS = {
      "/api/auth/**", "/gis/**", "/files/**", "/api/v1/createNotification", "/api/file/v1/**"
  };

  @Value("${spring.profiles.active}")
  String activeProfile;

  @Value("${frontEndUrl}")
  String frontEndUrl;

  @Autowired
  UserDetailsServiceImpl userDetailsService;

  @Autowired
  private AuthEntryPointJwt unauthorizedHandler;

  @Bean
  AuthTokenFilter authenticationJwtTokenFilter() {
    return new AuthTokenFilter();
  }

  @Autowired
  private AuditLogRepository auditRepository;

  @Bean
  DaoAuthenticationProvider authenticationProvider() {
    DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();

    authProvider.setUserDetailsService(userDetailsService);
    authProvider.setPasswordEncoder(passwordEncoder());

    return authProvider;
  }

  @Bean
  AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) throws Exception {
    return authConfig.getAuthenticationManager();
  }

  @Bean
  public PasswordEncoder passwordEncoder() {
    return new BCryptPasswordEncoder(12);
  }

  @Bean
  UrlBasedCorsConfigurationSource corsConfigurationSource() {
    CorsConfiguration corsConfig = new CorsConfiguration();

    List<String> allowedOrigins = Arrays.stream(frontEndUrl.split(","))
        .map(String::trim)
        .collect(Collectors.toList());

    corsConfig.setAllowedOrigins(allowedOrigins);
    corsConfig.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE"));

    // corsConfig.setAllowedHeaders(Arrays.asList("*"));
    corsConfig.setAllowedHeaders(Arrays.asList("Authorization", "Content-Type", "X-Requested-With"));
    corsConfig.setAllowCredentials(true);

    UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
    source.registerCorsConfiguration("/**", corsConfig);
    return source;
  }

  @Bean
  SecurityFilterChain filterChain(HttpSecurity http, DataSource dataSource) throws Exception {

    System.out.println("DataSource injected: " + dataSource);
    http.csrf(csrf -> csrf.disable())
        .cors(cors -> cors.configurationSource(corsConfigurationSource()))
        .exceptionHandling(exception -> exception.authenticationEntryPoint(unauthorizedHandler))
        .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
        .authorizeHttpRequests(auth -> auth
            .requestMatchers("/api/dashboard/**", "/api/profile/**", "/api/user/upload-profile-image", "/api/v1/**", "/api/analytics/**")
            .hasAnyRole("MASTER_ADMIN", "SUPER_ADMIN", "DISTRICT_ADMIN", "TEHSILDAR", "NAIB_TEHSILDAR", "PATWARI")
            .requestMatchers("/api/user/**").hasRole("USER")
            .requestMatchers("/api/admin/**").hasAnyAuthority("SUPER_ADMIN", "ADMIN")
            .requestMatchers("/api/tehsildar/**").hasRole("TEHSILDAR")
            .requestMatchers(PUBLIC_URLS)
            .permitAll()
            .anyRequest().authenticated());

    http.authenticationProvider(authenticationProvider());
    http.addFilterBefore(authenticationJwtTokenFilter(), UsernamePasswordAuthenticationFilter.class);
    // http.addFilterBefore(new AuditFilter(auditRepository),
    // UsernamePasswordAuthenticationFilter.class);
    http.addFilterAfter(new AuditFilter(auditRepository), AuthTokenFilter.class);

    http.headers(headers -> headers
        // Content-Security-Policy (new syntax)
        .contentSecurityPolicy(csp -> csp
            .policyDirectives(
                "default-src 'self'; img-src 'self' data:; script-src 'self'; style-src 'self' 'unsafe-inline'; frame-ancestors 'none'"))

        // ✅ Prevent framing/clickjacking
        .frameOptions(frame -> frame.deny())

        // ✅ Enforce HTTPS
        .httpStrictTransportSecurity(hsts -> hsts
            .includeSubDomains(true)
            .maxAgeInSeconds(31536000))

        // ✅ Add custom modern headers
        .addHeaderWriter((request, response) -> {
          response.addHeader("Cross-Origin-Embedder-Policy", "require-corp");
          response.addHeader("Cross-Origin-Resource-Policy", "same-origin");
          response.addHeader("Cross-Origin-Opener-Policy", "same-origin");
          response.addHeader("Permissions-Policy", "geolocation=(), microphone=(), camera=(), fullscreen=()");
        }));

    return http.build();
  }
}