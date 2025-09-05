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
}
