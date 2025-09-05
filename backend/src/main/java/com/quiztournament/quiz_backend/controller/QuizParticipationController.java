package com.quiztournament.quiz_backend.controller;

import com.quiztournament.quiz_backend.dto.QuizAnswerRequest;
import com.quiztournament.quiz_backend.dto.QuizResultResponse;
import com.quiztournament.quiz_backend.entity.Tournament;
import com.quiztournament.quiz_backend.service.QuizParticipationService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * REST Controller for Quiz Participation
 * Handles quiz participation, score submission, and results retrieval
 */
@RestController
@RequestMapping("/api/participation")
@CrossOrigin(origins = "http://localhost:3000")
public class QuizParticipationController {

    @Autowired
    private QuizParticipationService quizParticipationService;

    /**
     * Start quiz participation (Player only)
     * POST /api/participation/tournaments/{id}/start
     */
    @PostMapping("/tournaments/{id}/start")
    @PreAuthorize("hasRole('PLAYER')")
    public ResponseEntity<?> startQuizParticipation(@PathVariable Long id) {
        try {
            Map<String, Object> result = quizParticipationService.startQuizParticipation(id);

            Map<String, Object> responseBody = new HashMap<>();
            responseBody.put("success", true);
            responseBody.putAll(result);

            return ResponseEntity.ok(responseBody);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", e.getMessage());
            errorResponse.put("success", false);
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }

    /**
     * Submit complete quiz answers (Player only)
     * POST /api/participation/tournaments/{id}/submit
     */
    @PostMapping("/tournaments/{id}/submit")
    @PreAuthorize("hasRole('PLAYER')")
    public ResponseEntity<?> submitQuizAnswers(@PathVariable Long id,
                                               @Valid @RequestBody List<QuizAnswerRequest> answers) {
        try {
            QuizResultResponse result = quizParticipationService.submitQuizAnswers(id, answers);

            Map<String, Object> responseBody = new HashMap<>();
            responseBody.put("success", true);
            responseBody.put("result", result);
            responseBody.put("message", result.getPerformanceMessage());
            responseBody.put("grade", result.getGrade());

            return ResponseEntity.ok(responseBody);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", e.getMessage());
            errorResponse.put("success", false);
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }

    /**
     * Check participation eligibility (Player only)
     * GET /api/participation/tournaments/{id}/eligibility
     */
    @GetMapping("/tournaments/{id}/eligibility")
    @PreAuthorize("hasRole('PLAYER')")
    public ResponseEntity<?> checkParticipationEligibility(@PathVariable Long id) {
        try {
            Map<String, Object> eligibility = quizParticipationService.checkParticipationEligibility(id);

            Map<String, Object> responseBody = new HashMap<>();
            responseBody.put("success", true);
            responseBody.putAll(eligibility);

            return ResponseEntity.ok(responseBody);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", e.getMessage());
            errorResponse.put("success", false);
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }

    /**
     * Get user's quiz history (Player only)
     * GET /api/participation/my-quiz-history
     */
    @GetMapping("/my-quiz-history")
    @PreAuthorize("hasRole('PLAYER')")
    public ResponseEntity<?> getUserQuizHistory() {
        try {
}
