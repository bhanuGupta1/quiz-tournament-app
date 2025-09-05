package com.quiztournament.quiz_backend.service;

import com.quiztournament.quiz_backend.dto.OpenTDBQuestion;
import com.quiztournament.quiz_backend.dto.QuestionResponse;
import com.quiztournament.quiz_backend.entity.Tournament;
import com.quiztournament.quiz_backend.entity.User;
import com.quiztournament.quiz_backend.repository.TournamentRepository;
import com.quiztournament.quiz_backend.repository.UserRepository;
import com.quiztournament.quiz_backend.repository.UserTournamentScoreRepository;
import com.quiztournament.quiz_backend.service.CustomUserDetailsService.CustomUserPrincipal;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Service for managing quiz questions for tournaments
 * Handles question fetching, caching, and quiz session management
 */
@Service
public class QuestionService {

    @Autowired
    private OpenTDBService openTDBService;

    @Autowired
    private TournamentRepository tournamentRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserTournamentScoreRepository userTournamentScoreRepository;

    // In-memory cache for tournament questions
    // Key: tournamentId, Value: List of questions
    private final Map<Long, List<OpenTDBQuestion>> tournamentQuestionsCache = new ConcurrentHashMap<>();

    // User quiz sessions - tracks user progress through questions
    // Key: userId-tournamentId, Value: UserQuizSession
    private final Map<String, UserQuizSession> userQuizSessions = new ConcurrentHashMap<>();

    /**
     * Get questions for a tournament
     * Fetches from cache or OpenTDB API if not cached
     * @param tournamentId Tournament ID
     * @return List of questions for the tournament
     */
    public List<QuestionResponse> getTournamentQuestions(Long tournamentId) {
        Tournament tournament = tournamentRepository.findById(tournamentId)
                .orElseThrow(() -> new RuntimeException("Tournament not found with id: " + tournamentId));

        User currentUser = getCurrentUser();

        // Check if user has already participated
        if (userTournamentScoreRepository.existsByUserAndTournament(currentUser, tournament)) {
            throw new RuntimeException("You have already participated in this tournament");
        }

        // Check tournament status
        switch (tournament.getStatus()) {
            case UPCOMING:
                throw new RuntimeException("Tournament has not started yet");
            case PAST:
                throw new RuntimeException("Tournament has already ended");
            case ONGOING:
                // Proceed with questions
                break;
        }

        // Get or fetch questions for tournament
        List<OpenTDBQuestion> questions = getOrFetchQuestionsForTournament(tournament);

        // Convert to response format (without correct answers)
        List<QuestionResponse> questionResponses = new ArrayList<>();
        for (int i = 0; i < questions.size(); i++) {
            QuestionResponse response = QuestionResponse.fromOpenTDBQuestion(
                    questions.get(i), i + 1, questions.size()
            );
            questionResponses.add(response);
        }

        // Initialize user quiz session
        initializeUserQuizSession(currentUser.getId(), tournamentId, questions);

        return questionResponses;
    }

    /**
     * Get a specific question by number for a user's quiz session
     * @param tournamentId Tournament ID
     * @param questionNumber Question number (1-based)
     * @return Question response
     */
    public QuestionResponse getQuestionByNumber(Long tournamentId, Integer questionNumber) {
        User currentUser = getCurrentUser();
        String sessionKey = getSessionKey(currentUser.getId(), tournamentId);

        UserQuizSession session = userQuizSessions.get(sessionKey);
        if (session == null) {
            throw new RuntimeException("No active quiz session found. Please start the quiz first.");
        }

        if (questionNumber < 1 || questionNumber > session.getQuestions().size()) {
            throw new RuntimeException("Invalid question number: " + questionNumber);
}
