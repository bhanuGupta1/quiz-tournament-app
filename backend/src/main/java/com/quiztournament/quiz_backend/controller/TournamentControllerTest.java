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
        tournamentResponse.setAverageScore(0.0);
        tournamentResponse.setLikeCount(0L);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void createTournament_Success() throws Exception {
        // Given
        when(tournamentService.createTournament(any(TournamentCreateRequest.class)))
                .thenReturn(tournamentResponse);

        // When & Then
        mockMvc.perform(post("/api/tournaments")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Tournament created successfully"))
                .andExpect(jsonPath("$.tournament.id").value(1L))
                .andExpect(jsonPath("$.tournament.name").value("Test Tournament"))
                .andExpect(jsonPath("$.tournament.category").value("science"))
                .andExpect(jsonPath("$.tournament.difficulty").value("medium"));

        verify(tournamentService).createTournament(any(TournamentCreateRequest.class));
    }

    @Test
    @WithMockUser(roles = "PLAYER")
    void createTournament_PlayerRole_Forbidden() throws Exception {
        // When & Then
        mockMvc.perform(post("/api/tournaments")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isForbidden());

        verify(tournamentService, never()).createTournament(any(TournamentCreateRequest.class));
    }

    @Test
    void createTournament_NoAuthentication_Unauthorized() throws Exception {
        // When & Then
        mockMvc.perform(post("/api/tournaments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isUnauthorized());

        verify(tournamentService, never()).createTournament(any(TournamentCreateRequest.class));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void createTournament_ValidationError_BadRequest() throws Exception {
        // Given - Invalid request (missing name)
        TournamentCreateRequest invalidRequest = new TournamentCreateRequest();
        invalidRequest.setCategory("science");
        invalidRequest.setDifficulty("medium");
        invalidRequest.setStartDate(LocalDate.now().plusDays(5));
        invalidRequest.setEndDate(LocalDate.now().plusDays(10));
        invalidRequest.setMinPassingScore(70.0);

        // When & Then
        mockMvc.perform(post("/api/tournaments")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());

        verify(tournamentService, never()).createTournament(any(TournamentCreateRequest.class));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void getAllTournaments_Success() throws Exception {
        // Given
        List<TournamentResponse> tournaments = List.of(tournamentResponse);
        when(tournamentService.getAllTournaments()).thenReturn(tournaments);
