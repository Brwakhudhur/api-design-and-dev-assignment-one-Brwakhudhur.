package pettopia.api.com.config;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Date;
import java.util.function.Function;

/**
 * Utility class for JWT token generation, validation, and extraction.
 * Handles all JWT operations including token creation, expiration checks, and claim extraction.
 */
@Component
public class JwtUtil {

    @Value("${jwt.secret:pettopia_secret_key_change_me_to_32_plus_chars_in_production}")
    private String secret;

    @Value("${jwt.accessToken.expiration:120000}")  // 2 minutes in ms
    private long accessTokenExpiration;

    private Key signingKey;

    /**
     * Initialize signing key from secret.
     */
    private Key getSigningKey() {
        if (signingKey == null) {
            byte[] apiKeyBytes = secret.getBytes(StandardCharsets.UTF_8);
            this.signingKey = new SecretKeySpec(apiKeyBytes, 0, apiKeyBytes.length, SignatureAlgorithm.HS256.getJcaName());
        }
        return signingKey;
    }

    /**
     * Extract username from JWT token.
     */
    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    /**
     * Extract expiration date from JWT token.
     */
    public Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    /**
     * Extract specific claim from token.
     */
    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    /**
     * Extract all claims from token.
     */
    private Claims extractAllClaims(String token) {
        try {
            return Jwts.parser()
                    .setSigningKey(getSigningKey())
                    .parseClaimsJws(token)
                    .getBody();
        } catch (Exception e) {
            throw new RuntimeException("Invalid token", e);
        }
    }

    /**
     * Check if token is expired.
     */
    public Boolean isTokenExpired(String token) {
        try {
            return extractExpiration(token).before(new Date());
        } catch (Exception e) {
            return true;
        }
    }

    /**
     * Generate JWT access token for user.
     */
    public String generateToken(String username) {
        return Jwts.builder()
                .setSubject(username)
                .setIssuedAt(new Date(System.currentTimeMillis()))
                .setExpiration(new Date(System.currentTimeMillis() + accessTokenExpiration))
                .signWith(SignatureAlgorithm.HS256, getSigningKey())
                .compact();
    }

    /**
     * Validate JWT token.
     */
    public Boolean validateToken(String token, String username) {
        try {
            final String usernameFromToken = extractUsername(token);
            return (username.equals(usernameFromToken) && !isTokenExpired(token));
        } catch (Exception e) {
            return false;
        }
    }
}

