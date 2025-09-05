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
}
