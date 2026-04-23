package org.bisag.JKRevenue.security;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import javax.sql.DataSource;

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
    corsConfig.setAllowedMethods(Arrays.asList("GET", "POST", "DELETE"));

    // corsConfig.setAllowedHeaders(Arrays.asList("*"));
    corsConfig.setAllowedHeaders(
        Arrays.asList("Authorization", "Content-Type", "X-Client-Type", "X-Client-Key"));
    corsConfig.setAllowCredentials(true);

    UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
    source.registerCorsConfiguration("/**", corsConfig);
    return source;
  }

  @Bean
  SecurityFilterChain filterChain(HttpSecurity http, DataSource dataSource) throws Exception {
    System.out.println("DataSource injected: " + dataSource);
    http
        .csrf(csrf -> csrf.disable())
        .cors(cors -> cors.configurationSource(corsConfigurationSource()))
        .exceptionHandling(ex -> ex.authenticationEntryPoint(unauthorizedHandler))
        .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
        .authorizeHttpRequests(auth -> auth
            .requestMatchers(PUBLIC_URLS).permitAll()
            .requestMatchers("/api/admin/**", "/api/khewat-amendment/**")
            .hasAnyRole("SUPER_ADMIN", "ADMIN", "STATE_ADMIN")
            .requestMatchers("/api/v1/jkrp/**").hasAnyRole("MASTER_ADMIN", "JKRP")
            .requestMatchers("/api/v1/ngdrs/**").hasAnyRole("MASTER_ADMIN", "NGDRS")
            .requestMatchers("/api/v1/bhunaksha/**").hasAnyRole("MASTER_ADMIN", "BHUNAKSHA")
            .requestMatchers("/api/dashboard/**", "/api/profile/**",
                "/api/v1/**", "/api/analytics/**", "/api/khewatModification/**")
            .hasAnyRole("MASTER_ADMIN", "SUPER_ADMIN", "STATE_ADMIN",
                "DISTRICT_ADMIN", "TEHSILDAR",
                "NAIB_TEHSILDAR", "PATWARI")
            .anyRequest().authenticated())
        .headers(headers -> headers
            .frameOptions(frame -> frame.deny())
            .contentSecurityPolicy(csp -> csp.policyDirectives(
                "default-src 'self'; " +
                    "script-src 'self'; " +
                    "style-src 'self' 'unsafe-inline'; " +
                    "img-src 'self' data:; " +
                    "font-src 'self'; " +
                    "connect-src 'self'; " +
                    "frame-ancestors 'none'; " +
                    "base-uri 'self'; " +
                    "form-action 'self'"))
            .httpStrictTransportSecurity(hsts -> hsts
                .includeSubDomains(true)
                .maxAgeInSeconds(31536000))
            .addHeaderWriter((request, response) -> {
              response.setHeader("X-Frame-Options", "DENY");
              response.setHeader("X-Content-Type-Options", "nosniff");
              response.setHeader("Referrer-Policy",
                  "strict-origin-when-cross-origin");
              response.setHeader("Cross-Origin-Embedder-Policy", "require-corp");
              response.setHeader("Cross-Origin-Resource-Policy", "same-origin");
              response.setHeader("Cross-Origin-Opener-Policy", "same-origin");
              response.setHeader("Permissions-Policy",
                  "geolocation=(), camera=(), microphone=(), fullscreen=()");
              response.setHeader("Cache-Control",
                  "no-store, no-cache, must-revalidate, max-age=0");
            }));
    http.authenticationProvider(authenticationProvider());
    http.addFilterBefore(authenticationJwtTokenFilter(),
        UsernamePasswordAuthenticationFilter.class);
    // http.addFilterAfter(new AuditFilter(auditRepository),
    // AuthTokenFilter.class);

    return http.build();
  }
}