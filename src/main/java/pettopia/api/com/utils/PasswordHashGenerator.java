package pettopia.api.com.utils;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * Utility to generate BCrypt password hashes for admin users.
 * Run this once to generate a hash, then use it in SQL INSERT/UPDATE statements.
 */
public class PasswordHashGenerator {
    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

        // Generate hash for "admin" password
        String password = "admin";
        String hash = encoder.encode(password);

        System.out.println("========================================");
        System.out.println("BCrypt Password Hash Generator");
        System.out.println("========================================");
        System.out.println("Plain password: " + password);
        System.out.println("BCrypt hash: " + hash);
        System.out.println("========================================");
        System.out.println("\nSQL to update admin_jane:");
        System.out.println("UPDATE admin_users");
        System.out.println("SET password_hash = '" + hash + "',");
        System.out.println("    updated_at = NOW()");
        System.out.println("WHERE username = 'admin_jane';");
        System.out.println("========================================");

        // Verify the hash works
        boolean matches = encoder.matches(password, hash);
        System.out.println("\nVerification test: " + (matches ? "✓ PASS" : "✗ FAIL"));
    }
}

