package pettopia.api.com.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import pettopia.api.com.entities.RefreshToken;
import pettopia.api.com.repositories.RefreshTokenRepository;

import java.time.Instant;
import java.util.Optional;

/**
 * Service for managing refresh tokens.
 * Handles creation, validation, and revocation of refresh tokens.
 */
@Service
public class RefreshTokenService {

    @Value("${jwt.refreshToken.expiration:604800000}")  // 7 days in ms
    private long refreshTokenExpiration;

    @Autowired
    private RefreshTokenRepository refreshTokenRepository;

    /**
     * Create a new refresh token for user.
     */
    public String createRefreshToken(String username) {
        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setUsername(username);
        refreshToken.setToken(generateRandomToken());
        refreshToken.setExpiryDate(Instant.now().plusMillis(refreshTokenExpiration));
        refreshToken.setRevoked(false);

        refreshTokenRepository.save(refreshToken);
        return refreshToken.getToken();
    }

    /**
     * Validate refresh token.
     */
    public boolean isValidRefreshToken(String token) {
        Optional<RefreshToken> refreshToken = refreshTokenRepository.findByToken(token);

        return refreshToken.isPresent() &&
               !refreshToken.get().isRevoked() &&
               refreshToken.get().getExpiryDate().isAfter(Instant.now());
    }

    /**
     * Get username from refresh token.
     */
    public String getUsernameFromToken(String token) {
        Optional<RefreshToken> refreshToken = refreshTokenRepository.findByToken(token);
        return refreshToken.map(RefreshToken::getUsername).orElse(null);
    }

    /**
     * Revoke refresh token.
     */
    public void revokeRefreshToken(String token) {
        Optional<RefreshToken> refreshToken = refreshTokenRepository.findByToken(token);
        if (refreshToken.isPresent()) {
            refreshToken.get().setRevoked(true);
            refreshTokenRepository.save(refreshToken.get());
        }
    }

    /**
     * Generate random token string.
     */
    private String generateRandomToken() {
        return java.util.UUID.randomUUID().toString();
    }
}

