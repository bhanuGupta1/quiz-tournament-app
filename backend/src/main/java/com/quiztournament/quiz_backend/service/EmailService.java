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
     * Send password reset email
     * @param user User requesting password reset
     * @param resetToken Password reset token
     */
    public void sendPasswordResetEmail(User user, String resetToken) {
        String subject = "Password Reset - Quiz Tournament";
        String resetUrl = frontendUrl + "/reset-password?token=" + resetToken;

        String messageBody = createPasswordResetEmailBody(user, resetUrl, resetToken);

        try {
            sendEmail(user.getEmail(), subject, messageBody);
            System.out.println("Password reset email sent to: " + user.getEmail());
        } catch (Exception e) {
            System.err.println("Failed to send password reset email to " + user.getEmail() + ": " + e.getMessage());
            throw new RuntimeException("Failed to send password reset email");
        }
    }

    /**
     * Send welcome email to new user
     * @param user Newly registered user
     */
    public void sendWelcomeEmail(User user) {
        String subject = "Welcome to Quiz Tournament!";
        String messageBody = createWelcomeEmailBody(user);

        CompletableFuture.runAsync(() -> {
            try {
                sendEmail(user.getEmail(), subject, messageBody);
                System.out.println("Welcome email sent to: " + user.getEmail());
            } catch (Exception e) {
                System.err.println("Failed to send welcome email to " + user.getEmail() + ": " + e.getMessage());
            }
        });
    }

    /**
     * Send quiz completion notification
     * @param user Player who completed quiz
     * @param tournament Tournament completed
     * @param score Final score
     * @param passed Whether user passed
     */
    public void sendQuizCompletionEmail(User user, Tournament tournament, Integer score, Boolean passed) {
        String subject = "Quiz Completed: " + tournament.getName();
        String messageBody = createQuizCompletionEmailBody(user, tournament, score, passed);

        CompletableFuture.runAsync(() -> {
            try {
                sendEmail(user.getEmail(), subject, messageBody);
                System.out.println("Quiz completion email sent to: " + user.getEmail());
            } catch (Exception e) {
                System.err.println("Failed to send quiz completion email to " + user.getEmail() + ": " + e.getMessage());
            }
        });
    }

    /**
     * Core email sending method
     * @param to Recipient email address
     * @param subject Email subject
     * @param text Email body
     */
    private void sendEmail(String to, String subject, String text) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(to);
            message.setSubject(subject);
            message.setText(text);

            mailSender.send(message);
