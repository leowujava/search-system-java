package com.search.common.core;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Collection;
import java.util.Set;

@Data
@NoArgsConstructor
public class SecurityUser implements org.springframework.security.core.userdetails.UserDetails {
    private Long userId;
    private String username;
    private String password;
    private Boolean disabled;
    private Set<String> permissions;
    private Collection<? extends org.springframework.security.core.GrantedAuthority> authorities;

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return !Boolean.TRUE.equals(disabled);
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return !Boolean.TRUE.equals(disabled);
    }
}