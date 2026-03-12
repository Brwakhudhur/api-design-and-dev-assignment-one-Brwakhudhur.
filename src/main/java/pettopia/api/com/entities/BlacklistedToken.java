package pettopia.api.com.entities;

import jakarta.persistence.*;
import java.time.Instant;

/**
 * Entity for storing blacklisted access tokens.
 */
@Entity
@Table(name = "blacklisted_tokens")
public class BlacklistedToken {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, columnDefinition = "LONGTEXT")
    private String token;

    @Column(nullable = false)
    private Instant blacklistedAt;

    public BlacklistedToken() {}

    public BlacklistedToken(String token, Instant blacklistedAt) {
        this.token = token;
        this.blacklistedAt = blacklistedAt;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public Instant getBlacklistedAt() {
        return blacklistedAt;
    }

    public void setBlacklistedAt(Instant blacklistedAt) {
        this.blacklistedAt = blacklistedAt;
    }

    @Override
    public String toString() {
        return "BlacklistedToken{" +
                "id=" + id +
                ", blacklistedAt=" + blacklistedAt +
                '}';
    }
}

