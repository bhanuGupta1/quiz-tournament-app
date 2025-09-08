package com.quiztournament.quiz_backend.service;

import com.quiztournament.quiz_backend.dto.TournamentCreateRequest;
import com.quiztournament.quiz_backend.dto.TournamentResponse;
import com.quiztournament.quiz_backend.dto.TournamentUpdateRequest;
import com.quiztournament.quiz_backend.entity.Tournament;
import com.quiztournament.quiz_backend.entity.TournamentStatus;
import com.quiztournament.quiz_backend.entity.User;
import com.quiztournament.quiz_backend.entity.UserRole;
import com.quiztournament.quiz_backend.repository.TournamentRepository;
import com.quiztournament.quiz_backend.repository.UserRepository;
import com.quiztournament.quiz_backend.service.CustomUserDetailsService.CustomUserPrincipal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * Unit tests for TournamentService
 * Tests tournament CRUD operations, validation, and business logic
 */
@ExtendWith(MockitoExtension.class)
class TournamentServiceTest {

    @Mock
    private TournamentRepository tournamentRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private EmailService emailService;

    @Mock
    private SecurityContext securityContext;

    @Mock
    private Authentication authentication;

    @Mock
    private CustomUserPrincipal userPrincipal;

    @InjectMocks
    private TournamentService tournamentService;

    private User adminUser;
    private User playerUser;
    private Tournament tournament;
    private TournamentCreateRequest createRequest;

    @BeforeEach
    void setUp() {
        // Create test admin user
        adminUser = new User();
        adminUser.setId(1L);
        adminUser.setUsername("admin");
        adminUser.setFirstName("Admin");
        adminUser.setLastName("User");
        adminUser.setEmail("admin@test.com");
        adminUser.setRole(UserRole.ADMIN);

        // Create test player user
        playerUser = new User();
        playerUser.setId(2L);
        playerUser.setUsername("player");
        playerUser.setFirstName("Player");
        playerUser.setLastName("User");
        playerUser.setEmail("player@test.com");
        playerUser.setRole(UserRole.PLAYER);

        // Create test tournament
        tournament = new Tournament();
        tournament.setId(1L);
        tournament.setName("Test Tournament");
        tournament.setCategory("science");
        tournament.setDifficulty("medium");
        tournament.setStartDate(LocalDate.now().plusDays(1));
        tournament.setEndDate(LocalDate.now().plusDays(7));
        tournament.setMinPassingScore(70.0);
        tournament.setCreatedBy(adminUser);

        // Create test request
        createRequest = new TournamentCreateRequest();
        createRequest.setName("New Tournament");
        createRequest.setCategory("history");
        createRequest.setDifficulty("easy");
        createRequest.setStartDate(LocalDate.now().plusDays(2));
        createRequest.setEndDate(LocalDate.now().plusDays(8));
        createRequest.setMinPassingScore(60.0);
    }

    @Test
    void createTournament_Success() {
        // Given
        when(userPrincipal.getId()).thenReturn(adminUser.getId());
        when(userRepository.findById(adminUser.getId())).thenReturn(Optional.of(adminUser));
        when(tournamentRepository.save(any(Tournament.class))).thenReturn(tournament);
        doNothing().when(emailService).sendNewTournamentNotification(any(Tournament.class), eq(adminUser));

        // Mock security context
        try (MockedStatic<SecurityContextHolder> mockedSecurityContext = mockStatic(SecurityContextHolder.class)) {
            mockedSecurityContext.when(SecurityContextHolder::getContext).thenReturn(securityContext);
            when(securityContext.getAuthentication()).thenReturn(authentication);
            when(authentication.getPrincipal()).thenReturn(userPrincipal);

            // When
            TournamentResponse response = tournamentService.createTournament(createRequest);

            // Then
            assertThat(response).isNotNull();
            assertThat(response.getName()).isEqualTo(tournament.getName());
            assertThat(response.getCategory()).isEqualTo(tournament.getCategory());
            assertThat(response.getDifficulty()).isEqualTo(tournament.getDifficulty());

            verify(tournamentRepository).save(any(Tournament.class));
            verify(emailService).sendNewTournamentNotification(any(Tournament.class), eq(adminUser));
        }
    }

    @Test
    void createTournament_NonAdminUser_ThrowsException() {
        // Given
        User nonAdminUser = new User();
        nonAdminUser.setId(3L);
        nonAdminUser.setRole(UserRole.PLAYER);

        when(userPrincipal.getId()).thenReturn(nonAdminUser.getId());
        when(userRepository.findById(nonAdminUser.getId())).thenReturn(Optional.of(nonAdminUser));

        try (MockedStatic<SecurityContextHolder> mockedSecurityContext = mockStatic(SecurityContextHolder.class)) {
            mockedSecurityContext.when(SecurityContextHolder::getContext).thenReturn(securityContext);
            when(securityContext.getAuthentication()).thenReturn(authentication);
            when(authentication.getPrincipal()).thenReturn(userPrincipal);
