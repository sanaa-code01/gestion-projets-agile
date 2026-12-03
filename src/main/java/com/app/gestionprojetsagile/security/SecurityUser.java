package com.app.gestionprojetsagile.security;

import com.app.gestionprojetsagile.entity.User;
import com.app.gestionprojetsagile.enums.Role;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

/**
 * <b>Adapter pattern</b>: adapts our {@link User} entity to Spring Security's {@link UserDetails}.
 * The entity stays free of any security concern (Single Responsibility).
 */
public class SecurityUser implements UserDetails {

    private final Long id;
    private final String username;
    private final String password;
    private final Role role;

    public SecurityUser(User user) {
        this.id = user.getId();
        this.username = user.getUsername();
        this.password = user.getPassword();
        this.role = user.getRole();
    }

    public Long getId() {
        return id;
    }

    public Role getRole() {
        return role;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + role.name()));
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public String getUsername() {
        return username;
    }
}
