package com.quiztournament.quiz_backend.controller;

import com.quiztournament.quiz_backend.service.TournamentLikeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * REST Controller for Tournament Like/Unlike functionality
 * Handles tournament popularity and user preferences
 */
@RestController
@RequestMapping("/api/tournaments")
@CrossOrigin(origins = "http://localhost:3000")
public class TournamentLikeController {

    @Autowired
    private TournamentLikeService tournamentLikeService;

    /**
     * Like a tournament (Player only)
     * POST /api/tournaments/{id}/like
     */
    @PostMapping("/{id}/like")
    @PreAuthorize("hasRole('PLAYER')")
    public ResponseEntity<?> likeTournament(@PathVariable Long id) {
        try {
            Map<String, Object> result = tournamentLikeService.likeTournament(id);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", e.getMessage());
            errorResponse.put("success", false);
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }

    /**
     * Unlike a tournament (Player only)
     * DELETE /api/tournaments/{id}/like
     */
    @DeleteMapping("/{id}/like")
    @PreAuthorize("hasRole('PLAYER')")
    public ResponseEntity<?> unlikeTournament(@PathVariable Long id) {
        try {
            Map<String, Object> result = tournamentLikeService.unlikeTournament(id);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", e.getMessage());
            errorResponse.put("success", false);
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }

    /**
     * Toggle like status for a tournament (Player only)
     * PUT /api/tournaments/{id}/like
     */
    @PutMapping("/{id}/like")
    @PreAuthorize("hasRole('PLAYER')")
    public ResponseEntity<?> toggleTournamentLike(@PathVariable Long id) {
        try {
            Map<String, Object> result = tournamentLikeService.toggleTournamentLike(id);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", e.getMessage());
            errorResponse.put("success", false);
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }

    /**
     * Get tournament like status (Authenticated users)
     * GET /api/tournaments/{id}/like-status
     */
    @GetMapping("/{id}/like-status")
    public ResponseEntity<?> getTournamentLikeStatus(@PathVariable Long id) {
        try {
            Map<String, Object> result = tournamentLikeService.getTournamentLikeStatus(id);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
}
