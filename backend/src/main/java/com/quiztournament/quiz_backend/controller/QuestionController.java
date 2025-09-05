package com.quiztournament.quiz_backend.controller;

import com.quiztournament.quiz_backend.dto.QuestionResponse;
import com.quiztournament.quiz_backend.service.QuestionService;
import com.quiztournament.quiz_backend.service.OpenTDBService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * REST Controller for Question operations
 * Handles quiz questions, answers validation, and quiz session management
 */
@RestController
@RequestMapping("/api/tournaments")
@CrossOrigin(origins = "http://localhost:3000")
public class QuestionController {

    @Autowired
    private QuestionService questionService;

    @Autowired
    private OpenTDBService openTDBService;

    /**
     * Get all questions for a tournament (Player only)
     * GET /api/tournaments/{id}/questions
     */
    @GetMapping("/{id}/questions")
    @PreAuthorize("hasRole('PLAYER')")
    public ResponseEntity<?> getTournamentQuestions(@PathVariable Long id) {
        try {
            List<QuestionResponse> questions = questionService.getTournamentQuestions(id);

            Map<String, Object> responseBody = new HashMap<>();
            responseBody.put("questions", questions);
            responseBody.put("tournamentId", id);
            responseBody.put("totalQuestions", questions.size());
            responseBody.put("success", true);
            responseBody.put("message", "Quiz started! Good luck!");

            return ResponseEntity.ok(responseBody);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", e.getMessage());
            errorResponse.put("success", false);
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }

    /**
     * Get a specific question by number (Player only)
     * GET /api/tournaments/{id}/questions/{questionNumber}
     */
    @GetMapping("/{id}/questions/{questionNumber}")
    @PreAuthorize("hasRole('PLAYER')")
    public ResponseEntity<?> getQuestionByNumber(@PathVariable Long id,
                                                 @PathVariable Integer questionNumber) {
        try {
            QuestionResponse question = questionService.getQuestionByNumber(id, questionNumber);

            Map<String, Object> responseBody = new HashMap<>();
            responseBody.put("question", question);
            responseBody.put("tournamentId", id);
            responseBody.put("success", true);

            return ResponseEntity.ok(responseBody);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", e.getMessage());
            errorResponse.put("success", false);
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }

    /**
     * Submit answer for a question (Player only)
     * POST /api/tournaments/{id}/questions/{questionNumber}/answer
     */
    @PostMapping("/{id}/questions/{questionNumber}/answer")
    @PreAuthorize("hasRole('PLAYER')")
    public ResponseEntity<?> submitAnswer(@PathVariable Long id,
                                          @PathVariable Integer questionNumber,
                                          @Valid @RequestBody AnswerSubmissionRequest request) {
        try {
            QuestionService.AnswerValidationResult result = questionService.validateAnswer(
                    id, questionNumber, request.getAnswer()
            );

            Map<String, Object> responseBody = new HashMap<>();
            responseBody.put("correct", result.isCorrect());
            responseBody.put("correctAnswer", result.getCorrectAnswer());
            responseBody.put("userAnswer", result.getUserAnswer());
}
