package com.quiztournament.quiz_backend.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.quiztournament.quiz_backend.dto.TournamentCreateRequest;
import com.quiztournament.quiz_backend.dto.TournamentResponse;
import com.quiztournament.quiz_backend.dto.TournamentUpdateRequest;
import com.quiztournament.quiz_backend.entity.TournamentStatus;
import com.quiztournament.quiz_backend.service.TournamentService;
import com.quiztournament.quiz_backend.util.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Controller tests for TournamentController
 * Tests REST endpoints with MockMvc and security
 */
@WebMvcTest(TournamentController.class)
class TournamentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private TournamentService tournamentService;

    @MockBean
    private JwtUtil jwtUtil;

    @Autowired
    private ObjectMapper objectMapper;

    private TournamentCreateRequest createRequest;
    private TournamentUpdateRequest updateRequest;
    private TournamentResponse tournamentResponse;

    @BeforeEach
    void setUp() {
        createRequest = new TournamentCreateRequest();
        createRequest.setName("Test Tournament");
        createRequest.setCategory("science");
        createRequest.setDifficulty("medium");
        createRequest.setStartDate(LocalDate.now().plusDays(5));
        createRequest.setEndDate(LocalDate.now().plusDays(10));
        createRequest.setMinPassingScore(70.0);

        updateRequest = new TournamentUpdateRequest();
        updateRequest.setName("Updated Tournament Name");
        updateRequest.setStartDate(LocalDate.now().plusDays(6));
        updateRequest.setEndDate(LocalDate.now().plusDays(11));

        tournamentResponse = new TournamentResponse();
        tournamentResponse.setId(1L);
        tournamentResponse.setName("Test Tournament");
        tournamentResponse.setCategory("science");
        tournamentResponse.setDifficulty("medium");
        tournamentResponse.setStartDate(LocalDate.now().plusDays(5));
        tournamentResponse.setEndDate(LocalDate.now().plusDays(10));
        tournamentResponse.setMinPassingScore(70.0);
        tournamentResponse.setStatus(TournamentStatus.UPCOMING);
        tournamentResponse.setCreatedBy("admin");
        tournamentResponse.setCreatedAt(LocalDateTime.now());
        tournamentResponse.setParticipantCount(0L);
