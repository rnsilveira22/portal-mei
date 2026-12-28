package br.com.meuportalmei.security;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

public class UserPrincipal implements UserDetails {

    private final UUID userId;
    private final UUID meiId;
    private final String email;
    private final String passwordHash;
    private final boolean active;
    private final String planCode;

    public UserPrincipal(UUID userId, UUID meiId, String email, String passwordHash, boolean active, String planCode) {
        this.userId = userId;
        this.meiId = meiId;
        this.email = email;
        this.passwordHash = passwordHash;
        this.active = active;
        this.planCode = planCode;
    }

    public UUID getUserId() {
        return userId;
    }

    public UUID getMeiId() {
        return meiId;
    }

    public String getPlanCode() {
        return planCode;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_USER"));
    }

    @Override
    public String getPassword() {
        return passwordHash;
    }

    @Override
    public String getUsername() {
        return email;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return active;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return active;
    }
}
