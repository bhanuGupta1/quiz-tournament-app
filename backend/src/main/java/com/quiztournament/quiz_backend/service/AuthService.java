package com.quiztournament.quiz_backend.service;

import com.quiztournament.quiz_backend.entity.User;
import com.quiztournament.quiz_backend.entity.UserRole;
import com.quiztournament.quiz_backend.repository.UserRepository;
import com.quiztournament.quiz_backend.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Service for handling user authentication operations
 * Manages user registration, login, and token generation
 */
@Service
public class AuthService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private CustomUserDetailsService userDetailsService;

    @Autowired
    private JwtUtil jwtUtil;

    /**
     * Register a new admin user
     * @param user User details for registration
     * @return Registered user with encoded password
     */
    public User registerAdmin(User user) {
        // Validate username and email are unique
        if (userRepository.existsByUsername(user.getUsername())) {
            throw new RuntimeException("Username already exists");
        }
        if (userRepository.existsByEmail(user.getEmail())) {
            throw new RuntimeException("Email already exists");
        }

        // Set role and encode password
        user.setRole(UserRole.ADMIN);
        user.setPassword(passwordEncoder.encode(user.getPassword()));

        return userRepository.save(user);
    }

    /**
     * Register a new player user
     * @param user User details for registration
     * @return Registered user with encoded password
     */
    public User registerPlayer(User user) {
        // Validate username and email are unique
        if (userRepository.existsByUsername(user.getUsername())) {
            throw new RuntimeException("Username already exists");
        }
        if (userRepository.existsByEmail(user.getEmail())) {
            throw new RuntimeException("Email already exists");
        }

        // Set role and encode password
        user.setRole(UserRole.PLAYER);
        user.setPassword(passwordEncoder.encode(user.getPassword()));

        return userRepository.save(user);
    }

    /**
     * Authenticate user and generate JWT token
     * @param username Username or email
     * @param password Plain text password
     * @return Authentication response with token and user info
     */
    public Map<String, Object> login(String username, String password) {
        try {
            // Authenticate user
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(username, password)
            );

            // Load user details
            UserDetails userDetails = userDetailsService.loadUserByUsername(username);
            CustomUserDetailsService.CustomUserPrincipal userPrincipal =
                    (CustomUserDetailsService.CustomUserPrincipal) userDetails;

            // Generate JWT token with user role
            Map<String, Object> claims = new HashMap<>();
            claims.put("role", userPrincipal.getRole());
            claims.put("userId", userPrincipal.getId());
            claims.put("email", userPrincipal.getEmail());

            String token = jwtUtil.generateToken(userDetails, claims);

            // Prepare response
            Map<String, Object> response = new HashMap<>();
            response.put("token", token);
            response.put("user", createUserResponse(userPrincipal.getUser()));
            response.put("message", "Login successful");

            return response;

        } catch (Exception e) {
            throw new RuntimeException("Invalid username or password");
        }
    }

    /**
     * Create default admin user (admin/op@1234) if it doesn't exist
     */
    public void createDefaultAdmin() {
        if (!userRepository.existsByUsername("admin")) {
