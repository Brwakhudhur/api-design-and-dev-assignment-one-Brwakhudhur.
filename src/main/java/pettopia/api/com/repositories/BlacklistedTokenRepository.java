package pettopia.api.com.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pettopia.api.com.entities.BlacklistedToken;

import java.util.Optional;

/**
 * Repository for BlacklistedToken entity.
 */
@Repository
public interface BlacklistedTokenRepository extends JpaRepository<BlacklistedToken, Long> {
    Optional<BlacklistedToken> findByToken(String token);
}

