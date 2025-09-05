package com.quiztournament.quiz_backend.service;

import com.quiztournament.quiz_backend.entity.Tournament;
import com.quiztournament.quiz_backend.entity.User;
import com.quiztournament.quiz_backend.entity.UserRole;
import com.quiztournament.quiz_backend.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

/**
 * Service for handling email notifications
 * Manages tournament notifications, password reset emails, and other system communications
 */
@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    @Autowired
    private UserRepository userRepository;

    @Value("${spring.mail.username:noreply@quiztournament.com}")
    private String fromEmail;

    @Value("${app.frontend.url:http://localhost:3000}")
    private String frontendUrl;

    @Value("${app.backend.url:http://localhost:8080}")
    private String backendUrl;

    /**
     * Send email notification to all players when new tournament is created
     * @param tournament Newly created tournament
     * @param createdBy Admin who created the tournament
     */
    public void sendNewTournamentNotification(Tournament tournament, User createdBy) {
        // Get all players (exclude admin users)
        List<User> players = userRepository.findByRole(UserRole.PLAYER);

        if (players.isEmpty()) {
            System.out.println("No players found to notify about new tournament");
            return;
        }

        String subject = "New Quiz Tournament Available: " + tournament.getName();
        String messageBody = createNewTournamentEmailBody(tournament, createdBy);

        // Send emails asynchronously to all players
        CompletableFuture.runAsync(() -> {
            for (User player : players) {
                try {
                    sendEmail(player.getEmail(), subject, messageBody);
                    System.out.println("Tournament notification sent to: " + player.getEmail());
                } catch (Exception e) {
                    System.err.println("Failed to send email to " + player.getEmail() + ": " + e.getMessage());
                }
            }
        });

        System.out.println("Tournament notification initiated for " + players.size() + " players");
    }

    /**
