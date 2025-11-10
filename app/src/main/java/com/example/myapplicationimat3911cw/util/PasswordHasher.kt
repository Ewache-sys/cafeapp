package com.example.myapplicationimat3911cw.util

import java.security.MessageDigest
import java.security.SecureRandom

/**
 * Utility class for password hashing and security
 * Implements SHA-256 hashing for password storage
 * 
 * Security Best Practice: Passwords should never be stored in plain text
 */
object PasswordHasher {
    private const val ALGORITHM = "SHA-256"

    /**
     * Hash a password using SHA-256
     * @param password The plain text password
     * @return The hashed password as a hexadecimal string
     */
    fun hashPassword(password: String): String {
        val digest = MessageDigest.getInstance(ALGORITHM)
        val hash = digest.digest(password.toByteArray(Charsets.UTF_8))
        return hash.joinToString("") { "%02x".format(it) }
    }

    /**
     * Verify a password against a hash
     * @param password The plain text password to verify
     * @param hash The stored hash to compare against
     * @return true if password matches hash, false otherwise
     */
    fun verifyPassword(password: String, hash: String): Boolean {
        return hashPassword(password) == hash
    }

    /**
     * Generate a random salt (optional - for enhanced security)
     * Note: Current implementation uses simple hashing.
     * For production, consider using salted hashing (BCrypt, Argon2, etc.)
     */
    fun generateSalt(): String {
        val random = SecureRandom()
        val salt = ByteArray(16)
        random.nextBytes(salt)
        return salt.joinToString("") { "%02x".format(it) }
    }
}

