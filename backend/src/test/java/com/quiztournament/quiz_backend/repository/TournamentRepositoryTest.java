package com.quiztournament.quiz_backend.repository;

import com.quiztournament.quiz_backend.entity.Tournament;
import com.quiztournament.quiz_backend.entity.User;
import com.quiztournament.quiz_backend.entity.UserRole;
import com.quiztournament.quiz_backend.entity.UserTournamentScore;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.*;

/**
 * Repository tests for TournamentRepository
 * Tests JPA queries and database operations
 */
@DataJpaTest
class TournamentRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private TournamentRepository tournamentRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserTournamentScoreRepository userTournamentScoreRepository;

    private User adminUser;
    private User playerUser;
    private Tournament upcomingTournament;
    private Tournament ongoingTournament;
    private Tournament pastTournament;

    @BeforeEach
    void setUp() {
        // Create test users
        adminUser = new User();
        adminUser.setUsername("admin");
        adminUser.setFirstName("Admin");
        adminUser.setLastName("User");
        adminUser.setEmail("admin@test.com");
        adminUser.setPassword("password");
        adminUser.setRole(UserRole.ADMIN);
        adminUser = entityManager.persistAndFlush(adminUser);

        playerUser = new User();
        playerUser.setUsername("player");
        playerUser.setFirstName("Player");
        playerUser.setLastName("User");
        playerUser.setEmail("player@test.com");
        playerUser.setPassword("password");
        playerUser.setRole(UserRole.PLAYER);
        playerUser = entityManager.persistAndFlush(playerUser);

        // Create tournaments with different statuses
        upcomingTournament = new Tournament();
        upcomingTournament.setName("Upcoming Tournament");
        upcomingTournament.setCategory("science");
        upcomingTournament.setDifficulty("easy");
        upcomingTournament.setStartDate(LocalDate.now().plusDays(5));
        upcomingTournament.setEndDate(LocalDate.now().plusDays(10));
        upcomingTournament.setMinPassingScore(60.0);
        upcomingTournament.setCreatedBy(adminUser);
        upcomingTournament = entityManager.persistAndFlush(upcomingTournament);

        ongoingTournament = new Tournament();
        ongoingTournament.setName("Ongoing Tournament");
        ongoingTournament.setCategory("history");
        ongoingTournament.setDifficulty("medium");
        ongoingTournament.setStartDate(LocalDate.now().minusDays(2));
        ongoingTournament.setEndDate(LocalDate.now().plusDays(3));
        ongoingTournament.setMinPassingScore(70.0);
        ongoingTournament.setCreatedBy(adminUser);
        ongoingTournament = entityManager.persistAndFlush(ongoingTournament);

        pastTournament = new Tournament();
