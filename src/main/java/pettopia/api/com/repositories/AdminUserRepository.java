package pettopia.api.com.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import pettopia.api.com.entities.AdminUser;
import java.util.Optional;

/**
 * Repository for AdminUser entities.
 * Provides queries for authentication and authorization.
 */
public interface AdminUserRepository extends JpaRepository<AdminUser, Integer> {

    /**
     * Finds an admin user by username.
     * @param username the admin username
     * @return Optional containing the admin user if found
     */
    Optional<AdminUser> findByUsername(String username);
}

