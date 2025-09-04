package com.quiztournament.quiz_backend.service;

import com.quiztournament.quiz_backend.dto.TournamentCreateRequest;
import com.quiztournament.quiz_backend.dto.TournamentUpdateRequest;
import com.quiztournament.quiz_backend.dto.TournamentResponse;
import com.quiztournament.quiz_backend.entity.Tournament;
import com.quiztournament.quiz_backend.entity.User;
import com.quiztournament.quiz_backend.entity.TournamentStatus;
import com.quiztournament.quiz_backend.repository.TournamentRepository;
import com.quiztournament.quiz_backend.repository.UserRepository;
import com.quiztournament.quiz_backend.service.CustomUserDetailsService.CustomUserPrincipal;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Service layer for Tournament operations
 * Handles business logic for tournament CRUD operations and statistics
 */
@Service
@Transactional
public class TournamentService {

    @Autowired
    private TournamentRepository tournamentRepository;

    @Autowired
    private UserRepository userRepository;

    /**
     * Create a new tournament
     * @param request Tournament creation data
     * @return Created tournament response
     */
    public TournamentResponse createTournament(TournamentCreateRequest request) {
        // Get current authenticated admin user
        User currentUser = getCurrentUser();

        // Validate that user is an admin (should be handled by security, but double-check)
        if (!currentUser.getRole().name().equals("ADMIN")) {
            throw new RuntimeException("Only admin users can create tournaments");
        }

        // Create tournament entity
        Tournament tournament = new Tournament();
        tournament.setName(request.getName());
        tournament.setCategory(request.getCategory());
        tournament.setDifficulty(request.getDifficulty());
        tournament.setStartDate(request.getStartDate());
        tournament.setEndDate(request.getEndDate());
        tournament.setMinPassingScore(request.getMinPassingScore());
        tournament.setCreatedBy(currentUser);

        // Save tournament
        Tournament savedTournament = tournamentRepository.save(tournament);

        return new TournamentResponse(savedTournament);
    }

    /**
     * Get all tournaments with statistics
     * @return List of tournament responses with stats
     */
    @Transactional(readOnly = true)
    public List<TournamentResponse> getAllTournaments() {
        List<Tournament> tournaments = tournamentRepository.findAll(Sort.by(Sort.Direction.DESC, "createdAt"));

        return tournaments.stream()
                .map(this::convertToResponseWithStats)
                .collect(Collectors.toList());
    }

    /**
     * Get tournament by ID
     * @param id Tournament ID
     * @return Tournament response
     */
    @Transactional(readOnly = true)
    public TournamentResponse getTournamentById(Long id) {
        Tournament tournament = tournamentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Tournament not found with id: " + id));

        return convertToResponseWithStats(tournament);
    }

    /**
     * Update tournament
     * @param id Tournament ID
     * @param request Update request data
     * @return Updated tournament response
     */
    public TournamentResponse updateTournament(Long id, TournamentUpdateRequest request) {
        Tournament tournament = tournamentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Tournament not found with id: " + id));

        // Validate that the current user is the creator or an admin
        User currentUser = getCurrentUser();
        if (!tournament.getCreatedBy().getId().equals(currentUser.getId()) &&
                !currentUser.getRole().name().equals("ADMIN")) {
            throw new RuntimeException("You can only update tournaments you created");
}
