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
        Map<Integer, String> correctAnswers = new HashMap<>();
        Map<Integer, Boolean> answerResults = new HashMap<>();
        int correctCount = 0;

        for (QuizAnswerRequest answer : answers) {
            if (answer.getQuestionNumber() < 1 || answer.getQuestionNumber() > 10) {
                throw new RuntimeException("Invalid question number: " + answer.getQuestionNumber());
            }

            // Validate answer with QuestionService
            QuestionService.AnswerValidationResult result = questionService.validateAnswer(
                    tournamentId, answer.getQuestionNumber(), answer.getAnswer()
            );

            userAnswers.put(answer.getQuestionNumber(), answer.getAnswer());
            correctAnswers.put(answer.getQuestionNumber(), result.getCorrectAnswer());
            answerResults.put(answer.getQuestionNumber(), result.isCorrect());

            if (result.isCorrect()) {
                correctCount++;
            }
        }

        // Calculate percentage and pass/fail
        double percentage = (correctCount / 10.0) * 100.0;
        boolean passed = percentage >= tournament.getMinPassingScore();

        // Save score to database
        UserTournamentScore userScore = new UserTournamentScore(currentUser, tournament, correctCount);
        userScore.setPassed(passed);
        userScore.setCompletedAt(LocalDateTime.now());

        UserTournamentScore savedScore = userTournamentScoreRepository.save(userScore);

        // Clean up quiz session
        questionService.clearTournamentCache(tournamentId);

        // Return detailed result
        return new QuizResultResponse(savedScore, userAnswers, correctAnswers, answerResults);
    }

    /**
     * Get user's quiz history
     * @return List of completed quizzes for current user
     */
    @Transactional(readOnly = true)
    public List<QuizResultResponse> getUserQuizHistory() {
        User currentUser = getCurrentUser();
        List<UserTournamentScore> scores = userTournamentScoreRepository.findByUserOrderByCompletedAtDesc(currentUser);

        return scores.stream()
                .map(QuizResultResponse::fromUserTournamentScore)
                .collect(Collectors.toList());
    }

    /**
     * Get tournament leaderboard
     * @param tournamentId Tournament ID
     * @return Ordered list of top scores
     */
    @Transactional(readOnly = true)
    public List<QuizResultResponse> getTournamentLeaderboard(Long tournamentId) {
        Tournament tournament = tournamentRepository.findById(tournamentId)
                .orElseThrow(() -> new RuntimeException("Tournament not found with id: " + tournamentId));

        List<UserTournamentScore> scores = userTournamentScoreRepository.findByTournamentOrderByScoreDesc(tournament);

        return scores.stream()
                .map(QuizResultResponse::fromUserTournamentScore)
                .collect(Collectors.toList());
    }

    /**
     * Get tournament leaderboard with limit
     * @param tournamentId Tournament ID
     * @param limit Maximum number of results
     * @return Top scores limited to specified count
     */
    @Transactional(readOnly = true)
    public List<QuizResultResponse> getTopScores(Long tournamentId, int limit) {
}
