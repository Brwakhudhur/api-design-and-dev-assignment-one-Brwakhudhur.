package pettopia.api.com.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import pettopia.api.com.entities.BlacklistedToken;
import pettopia.api.com.repositories.BlacklistedTokenRepository;

import java.time.Instant;
import java.util.Optional;

/**
 * Service for managing token blacklist.
 * Handles blacklisting of access tokens to prevent reuse after logout.
 */
@Service
public class TokenBlacklistService {

    @Autowired
    private BlacklistedTokenRepository blacklistedTokenRepository;

    /**
     * Store a token in the blacklist.
     */
    public void blacklistToken(String token) {
        BlacklistedToken blacklistedToken = new BlacklistedToken();
        blacklistedToken.setToken(token);
        blacklistedToken.setBlacklistedAt(Instant.now());
        blacklistedTokenRepository.save(blacklistedToken);
    }

    /**
     * Check if a token is blacklisted.
     */
    public boolean isBlacklisted(String token) {
        if (token == null) {
            return false;
        }
        Optional<BlacklistedToken> blacklistedToken = blacklistedTokenRepository.findByToken(token);
        return blacklistedToken.isPresent();
    }

    /**
     * Blacklist all previous tokens for a user.
     * (Optional: implement if you want to revoke all previous tokens on new login)
     */
    public void blacklistPreviousTokens(String username) {
        // This is optional - you can implement this based on requirements
        // For now, we'll skip as it would require tracking which tokens belong to which user
    }

    /**
     * Store newly issued token for tracking.
     * (Optional: implement if you want to track issued tokens)
     */
    public void storeToken(String username, String token) {
        // This is optional - can be used to track active tokens per user
    }
}

