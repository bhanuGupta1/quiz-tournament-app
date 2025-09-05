package com.quiztournament.quiz_backend.service;

import com.quiztournament.quiz_backend.entity.Tournament;
import com.quiztournament.quiz_backend.entity.TournamentLike;
import com.quiztournament.quiz_backend.entity.User;
import com.quiztournament.quiz_backend.repository.TournamentLikeRepository;
import com.quiztournament.quiz_backend.repository.TournamentRepository;
import com.quiztournament.quiz_backend.repository.UserRepository;
import com.quiztournament.quiz_backend.service.CustomUserDetailsService.CustomUserPrincipal;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Service for handling tournament like/unlike functionality
 * Manages user preferences and tournament popularity tracking
 */
@Service
@Transactional
public class TournamentLikeService {

    @Autowired
    private TournamentLikeRepository tournamentLikeRepository;

    @Autowired
    private TournamentRepository tournamentRepository;

    @Autowired
    private UserRepository userRepository;

    /**
     * Like a tournament
     * @param tournamentId Tournament ID to like
     * @return Like operation result
     */
    public Map<String, Object> likeTournament(Long tournamentId) {
        Tournament tournament = tournamentRepository.findById(tournamentId)
                .orElseThrow(() -> new RuntimeException("Tournament not found with id: " + tournamentId));

        User currentUser = getCurrentUser();

        // Check if user has already liked this tournament
        Optional<TournamentLike> existingLike = tournamentLikeRepository.findByUserAndTournament(currentUser, tournament);

        if (existingLike.isPresent()) {
            throw new RuntimeException("You have already liked this tournament");
        }

        // Create new like
        TournamentLike tournamentLike = new TournamentLike(currentUser, tournament);
        tournamentLikeRepository.save(tournamentLike);

        // Get updated like count
        long totalLikes = tournamentLikeRepository.countByTournament(tournament);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Tournament liked successfully");
        response.put("tournamentId", tournamentId);
        response.put("tournamentName", tournament.getName());
        response.put("totalLikes", totalLikes);
        response.put("userLiked", true);

        return response;
    }

    /**
     * Unlike a tournament
     * @param tournamentId Tournament ID to unlike
     * @return Unlike operation result
     */
    public Map<String, Object> unlikeTournament(Long tournamentId) {
        Tournament tournament = tournamentRepository.findById(tournamentId)
                .orElseThrow(() -> new RuntimeException("Tournament not found with id: " + tournamentId));

        User currentUser = getCurrentUser();

        // Check if user has liked this tournament
        Optional<TournamentLike> existingLike = tournamentLikeRepository.findByUserAndTournament(currentUser, tournament);

        if (existingLike.isEmpty()) {
            throw new RuntimeException("You have not liked this tournament yet");
        }

        // Remove like
        tournamentLikeRepository.delete(existingLike.get());

        // Get updated like count
        long totalLikes = tournamentLikeRepository.countByTournament(tournament);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Tournament unliked successfully");
        response.put("tournamentId", tournamentId);
        response.put("tournamentName", tournament.getName());
        response.put("totalLikes", totalLikes);
        response.put("userLiked", false);

        return response;
    }

    /**
     * Toggle like status for a tournament
     * @param tournamentId Tournament ID
     * @return Toggle operation result
     */
    public Map<String, Object> toggleTournamentLike(Long tournamentId) {
        Tournament tournament = tournamentRepository.findById(tournamentId)
                .orElseThrow(() -> new RuntimeException("Tournament not found with id: " + tournamentId));

        User currentUser = getCurrentUser();

        Optional<TournamentLike> existingLike = tournamentLikeRepository.findByUserAndTournament(currentUser, tournament);

        if (existingLike.isPresent()) {
            // Unlike the tournament
            tournamentLikeRepository.delete(existingLike.get());
            long totalLikes = tournamentLikeRepository.countByTournament(tournament);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("action", "unliked");
            response.put("message", "Tournament unliked successfully");
            response.put("tournamentId", tournamentId);
            response.put("tournamentName", tournament.getName());
            response.put("totalLikes", totalLikes);
            response.put("userLiked", false);
            return response;
        } else {
            // Like the tournament
            TournamentLike tournamentLike = new TournamentLike(currentUser, tournament);
            tournamentLikeRepository.save(tournamentLike);
            long totalLikes = tournamentLikeRepository.countByTournament(tournament);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("action", "liked");
            response.put("message", "Tournament liked successfully");
            response.put("tournamentId", tournamentId);
            response.put("tournamentName", tournament.getName());
            response.put("totalLikes", totalLikes);
            response.put("userLiked", true);
            return response;
        }
    }

    /**
     * Get tournament like status for current user
     * @param tournamentId Tournament ID
     * @return Like status and count
     */
    @Transactional(readOnly = true)
    public Map<String, Object> getTournamentLikeStatus(Long tournamentId) {
        Tournament tournament = tournamentRepository.findById(tournamentId)
                .orElseThrow(() -> new RuntimeException("Tournament not found with id: " + tournamentId));

        User currentUser = getCurrentUser();

        boolean userLiked = tournamentLikeRepository.existsByUserAndTournament(currentUser, tournament);
        long totalLikes = tournamentLikeRepository.countByTournament(tournament);

        Map<String, Object> response = new HashMap<>();
        response.put("tournamentId", tournamentId);
        response.put("tournamentName", tournament.getName());
        response.put("userLiked", userLiked);
        response.put("totalLikes", totalLikes);
        response.put("success", true);

        return response;
    }
