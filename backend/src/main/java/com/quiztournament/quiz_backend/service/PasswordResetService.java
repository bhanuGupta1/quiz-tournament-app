package com.quiztournament.quiz_backend.service;

import com.quiztournament.quiz_backend.entity.User;
import com.quiztournament.quiz_backend.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Service for handling password reset functionality
 * Manages password reset tokens and verification process
 */
@Service
@Transactional
public class PasswordResetService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private EmailService emailService;

    // In-memory storage for password reset tokens
    // In production, this should be stored in Redis or database
    private final Map<String, PasswordResetToken> resetTokens = new ConcurrentHashMap<>();

    // Constants
    private static final int TOKEN_LENGTH = 32;
    private static final int TOKEN_EXPIRY_HOURS = 1;
    private static final String CHARACTERS = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";

    /**
     * Initiate password reset process
     * @param email User's email address
     * @return Reset initiation result
     */
    public Map<String, Object> initiatePasswordReset(String email) {
        // Find user by email
        Optional<User> userOptional = userRepository.findByEmail(email);

        Map<String, Object> response = new HashMap<>();

        if (userOptional.isEmpty()) {
            // For security, don't reveal if email exists or not
            response.put("success", true);
            response.put("message", "If an account with this email exists, a password reset link has been sent.");
            return response;
        }

        User user = userOptional.get();

        // Generate reset token
        String resetToken = generateResetToken();

        // Store token with expiry
        PasswordResetToken tokenData = new PasswordResetToken(
                user.getId(),
                user.getEmail(),
                resetToken,
                LocalDateTime.now().plusHours(TOKEN_EXPIRY_HOURS)
        );

        resetTokens.put(resetToken, tokenData);

        // Clean up expired tokens
        cleanupExpiredTokens();

        // Send reset email
        try {
            emailService.sendPasswordResetEmail(user, resetToken);
        } catch (Exception e) {
            System.err.println("Failed to send password reset email: " + e.getMessage());
            response.put("success", false);
            response.put("error", "Failed to send password reset email");
            return response;
        }

        response.put("success", true);
        response.put("message", "If an account with this email exists, a password reset link has been sent.");
        response.put("tokenGenerated", true); // For testing purposes

        return response;
    }

    /**
     * Verify password reset token
     * @param token Reset token
     * @return Token verification result
     */
    public Map<String, Object> verifyResetToken(String token) {
        Map<String, Object> response = new HashMap<>();

        PasswordResetToken tokenData = resetTokens.get(token);

        if (tokenData == null) {
            response.put("valid", false);
            response.put("error", "Invalid or expired reset token");
            return response;
        }

        if (tokenData.isExpired()) {
            resetTokens.remove(token);
            response.put("valid", false);
            response.put("error", "Reset token has expired");
            return response;
        }

        // Find user to verify account still exists
        Optional<User> userOptional = userRepository.findById(tokenData.getUserId());
        if (userOptional.isEmpty()) {
            resetTokens.remove(token);
            response.put("valid", false);
            response.put("error", "User account not found");
            return response;
        }

        User user = userOptional.get();

        response.put("valid", true);
        response.put("email", user.getEmail());
        response.put("username", user.getUsername());
        response.put("expiresAt", tokenData.getExpiryTime());
        response.put("message", "Reset token is valid");

        return response;
    }

    /**
     * Reset password using token
     * @param token Reset token
