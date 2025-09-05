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
}
