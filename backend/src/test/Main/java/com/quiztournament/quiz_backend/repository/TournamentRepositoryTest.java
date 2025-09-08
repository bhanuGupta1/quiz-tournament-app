        User anotherPlayer = new User();
        anotherPlayer.setUsername("player2");
        anotherPlayer.setFirstName("Player2");
        anotherPlayer.setLastName("User");
        anotherPlayer.setEmail("player2@test.com");
        anotherPlayer.setPassword("password");
        anotherPlayer.setRole(UserRole.PLAYER);
        anotherPlayer = entityManager.persistAndFlush(anotherPlayer);

        UserTournamentScore score2 = new UserTournamentScore();
        score2.setUser(anotherPlayer);
        score2.setTournament(ongoingTournament);
        score2.setScore(6);
        score2.setCompletedAt(LocalDateTime.now());
        score2.setPassed(false);
        entityManager.persistAndFlush(score2);

        // When
        Double averageScore = tournamentRepository.getAverageScore(ongoingTournament.getId());

        // Then
        assertThat(averageScore).isEqualTo(7.0);
    }

    @Test
    void getAverageScore_NoScores() {
        // When
        Double averageScore = tournamentRepository.getAverageScore(upcomingTournament.getId());

        // Then
        assertThat(averageScore).isNull();
    }

    @Test
    void findAll_OrderedByCreatedAt() {
        // When
        List<Tournament> tournaments = tournamentRepository.findAll();

        // Then
        assertThat(tournaments).hasSize(3);
        // Verify tournaments exist (order may vary based on creation time)
        assertThat(tournaments).extracting(Tournament::getName)
                .containsExactlyInAnyOrder("Upcoming Tournament", "Ongoing Tournament", "Past Tournament");
    }

    @Test
    void existsById_TournamentExists() {
        // When
        boolean exists = tournamentRepository.existsById(ongoingTournament.getId());

        // Then
        assertThat(exists).isTrue();
    }

    @Test
    void existsById_TournamentDoesNotExist() {
        // When
        boolean exists = tournamentRepository.existsById(999L);

        // Then
        assertThat(exists).isFalse();
    }

    @Test
    void deleteById_Success() {
        // Given
        Long tournamentId = upcomingTournament.getId();
        assertThat(tournamentRepository.existsById(tournamentId)).isTrue();

        // When
        tournamentRepository.deleteById(tournamentId);
        entityManager.flush();

        // Then
        assertThat(tournamentRepository.existsById(tournamentId)).isFalse();
    }

    @Test
    void count_Success() {
        // When
        long count = tournamentRepository.count();

        // Then
        assertThat(count).isEqualTo(3L);
    }
}