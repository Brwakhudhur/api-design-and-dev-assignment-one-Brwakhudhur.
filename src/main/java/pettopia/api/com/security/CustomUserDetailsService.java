package pettopia.api.com.security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import pettopia.api.com.entities.AdminUser;
import pettopia.api.com.repositories.AdminUserRepository;

import java.util.ArrayList;
import java.util.Collection;

/**
 * Custom UserDetailsService for loading admin users and their roles.
 * Integrates with the AdminUser entity to provide authentication details.
 */
@Service
public class CustomUserDetailsService implements UserDetailsService {

    @Autowired
    private AdminUserRepository adminUserRepository;

    /**
     * Loads a user by username for authentication.
     * @param username the username (from AdminUser entity)
     * @return UserDetails with the user's roles and password
     * @throws UsernameNotFoundException if user doesn't exist
     */
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        AdminUser adminUser = adminUserRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User '" + username + "' not found"));

        Collection<GrantedAuthority> authorities = new ArrayList<>();

        // Add role with ROLE_ prefix (required by Spring Security)
        if (adminUser.getRole() != null) {
            authorities.add(new SimpleGrantedAuthority("ROLE_" + adminUser.getRole().toString().toUpperCase()));
        }

        // Check if user is active or inactive
        boolean isEnabled = adminUser.getStatus() == AdminUser.Status.active;

        return User.builder()
                .username(adminUser.getUsername())
                .password(adminUser.getPasswordHash() != null ? adminUser.getPasswordHash() : "")
                .authorities(authorities)
                .accountExpired(false)
                .accountLocked(false)
                .credentialsExpired(false)
                .disabled(!isEnabled)
                .build();
    }
}

