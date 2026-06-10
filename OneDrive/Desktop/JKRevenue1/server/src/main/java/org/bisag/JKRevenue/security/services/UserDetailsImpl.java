package org.bisag.JKRevenue.security.services;

import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;

import org.bisag.JKRevenue.models.User;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import com.fasterxml.jackson.annotation.JsonIgnore;

public class UserDetailsImpl implements UserDetails {
  private static final long serialVersionUID = 1L;

  private Long id;

  private String username;

  private String email;

  private String maskedEmail;

  private UUID uuid;

  @JsonIgnore
  private String password;

  private Collection<? extends GrantedAuthority> authorities;

  private boolean isDashboardVisible;

  private boolean isActive;

  public UserDetailsImpl(Long id, String username, String email, String maskedEmail, UUID uuid, String password,
      Collection<? extends GrantedAuthority> authorities, boolean isDashboardVisible, boolean isActive) {
    this.id = id;
    this.username = username;
    this.email = email;
    this.maskedEmail = maskedEmail;
    this.uuid = uuid;
    this.password = password;
    this.authorities = authorities;
    this.isDashboardVisible = isDashboardVisible;
    this.isActive = isActive;
  }

  public static UserDetailsImpl build(User user) {
    List<GrantedAuthority> authorities = user.getRoles().stream()
        .map(role -> new SimpleGrantedAuthority(role.getName().name()))
        .collect(Collectors.toList());

    return new UserDetailsImpl(
        user.getId(),
        user.getUsername(),
        user.getEmail(),
        user.getMaskedEmail(),
        user.getUuid(),
        user.getPassword(),
        authorities,
        user.isDashboardVisible(),
        user.getIsactive());
  }

  public boolean isDashboardVisible() {
    return isDashboardVisible;
  }

  public boolean isActive() {
    return isActive;
  }

  // public void setDashboardVisible(boolean isDashboardVisible) {
  // this.isDashboardVisible = isDashboardVisible;
  // }

  @Override
  public Collection<? extends GrantedAuthority> getAuthorities() {
    return authorities;
  }

  public Long getId() {
    return id;
  }

  public String getEmail() {
    return email;
  }

  public String getMaskedEmail() {
    return maskedEmail;
  }

  public UUID getUuid() {
    return uuid;
  }

  @Override
  public String getPassword() {
    return password;
  }

  @Override
  public String getUsername() {
    return username;
  }

  @Override
  public boolean isAccountNonExpired() {
    return true;
  }

  @Override
  public boolean isAccountNonLocked() {
    return true;
  }

  @Override
  public boolean isCredentialsNonExpired() {
    return true;
  }

  @Override
  public boolean isEnabled() {
    return true;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o)
      return true;
    if (o == null || getClass() != o.getClass())
      return false;
    UserDetailsImpl user = (UserDetailsImpl) o;
    return Objects.equals(id, user.id);
  }
}
