package com.quiztournament.quiz_backend.service;

import com.quiztournament.quiz_backend.dto.QuizAnswerRequest;
import com.quiztournament.quiz_backend.dto.QuizResultResponse;
import com.quiztournament.quiz_backend.entity.Tournament;
import com.quiztournament.quiz_backend.entity.User;
import com.quiztournament.quiz_backend.entity.UserTournamentScore;
import com.quiztournament.quiz_backend.repository.TournamentRepository;
import com.quiztournament.quiz_backend.repository.UserRepository;
import com.quiztournament.quiz_backend.repository.UserTournamentScoreRepository;
import com.quiztournament.quiz_backend.service.CustomUserDetailsService.CustomUserPrincipal;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Service for handling quiz participation and score persistence
 * Manages the complete quiz flow from start to finish with database integration
 */
@Service
@Transactional
public class QuizParticipationService {

    @Autowired
    private TournamentRepository tournamentRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserTournamentScoreRepository userTournamentScoreRepository;

    @Autowired
    private QuestionService questionService;

    /**
     * Start quiz participation for a tournament
     * @param tournamentId Tournament ID
     * @return Initial quiz session information
     */
    public Map<String, Object> startQuizParticipation(Long tournamentId) {
        Tournament tournament = tournamentRepository.findById(tournamentId)
                .orElseThrow(() -> new RuntimeException("Tournament not found with id: " + tournamentId));

        User currentUser = getCurrentUser();

        // Check if user has already participated
        if (userTournamentScoreRepository.existsByUserAndTournament(currentUser, tournament)) {
            throw new RuntimeException("You have already participated in this tournament");
        }

        // Validate tournament status
        switch (tournament.getStatus()) {
            case UPCOMING:
                throw new RuntimeException("Tournament has not started yet");
            case PAST:
                throw new RuntimeException("Tournament has already ended");
            case ONGOING:
                // Proceed with quiz start
                break;
        }

        // Start the quiz session (this will initialize questions)
        questionService.getTournamentQuestions(tournamentId);

        Map<String, Object> response = new HashMap<>();
        response.put("tournamentId", tournamentId);
        response.put("tournamentName", tournament.getName());
        response.put("category", tournament.getCategory());
        response.put("difficulty", tournament.getDifficulty());
        response.put("totalQuestions", 10);
        response.put("minPassingScore", tournament.getMinPassingScore());
        response.put("message", "Quiz started successfully! Good luck!");
        response.put("startedAt", LocalDateTime.now());

        return response;
    }

    /**
     * Submit quiz answers and calculate final score
     * @param tournamentId Tournament ID
     * @param answers List of answers submitted by user
     * @return Final quiz result with score persistence
     */
    public QuizResultResponse submitQuizAnswers(Long tournamentId, List<QuizAnswerRequest> answers) {
        Tournament tournament = tournamentRepository.findById(tournamentId)
                .orElseThrow(() -> new RuntimeException("Tournament not found with id: " + tournamentId));

        User currentUser = getCurrentUser();

        // Check if user has already participated
        if (userTournamentScoreRepository.existsByUserAndTournament(currentUser, tournament)) {
            throw new RuntimeException("You have already participated in this tournament");
        }

        // Validate we have exactly 10 answers
        if (answers.size() != 10) {
            throw new RuntimeException("Quiz must have exactly 10 answers. Received: " + answers.size());
        }

        // Validate and calculate score
        Map<Integer, String> userAnswers = new HashMap<>();
}
