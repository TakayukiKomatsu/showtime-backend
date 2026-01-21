package org.example.showtimebackend.auth.security;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class UserPrincipal implements UserDetails {

    private final UUID userId;
    private final UUID studioId;
    private final String email;
    private final String password;
    private final boolean active;
    private final Set<String> roles;
    private final Set<String> permissions;

    public UserPrincipal(UUID userId, UUID studioId, String email, String password,
                         boolean active, Set<String> roles, Set<String> permissions) {
        this.userId = userId;
        this.studioId = studioId;
        this.email = email;
        this.password = password;
        this.active = active;
        this.roles = roles;
        this.permissions = permissions;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        // Combine roles and permissions as authorities
        return Stream.concat(
                roles.stream().map(role -> new SimpleGrantedAuthority("ROLE_" + role)),
                permissions.stream().map(SimpleGrantedAuthority::new)
        ).collect(Collectors.toSet());
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public String getUsername() {
        return email;
    }

    @Override
    public boolean isEnabled() {
        return active;
    }

    public UUID getUserId() {
        return userId;
    }

    public UUID getStudioId() {
        return studioId;
    }

    public String getEmail() {
        return email;
    }

    public Set<String> getRoles() {
        return roles;
    }

    public Set<String> getPermissions() {
        return permissions;
    }
}
