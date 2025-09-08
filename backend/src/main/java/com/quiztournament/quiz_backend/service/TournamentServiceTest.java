        try (MockedStatic<SecurityContextHolder> mockedSecurityContext = mockStatic(SecurityContextHolder.class)) {
            mockedSecurityContext.when(SecurityContextHolder::getContext).thenReturn(securityContext);
            when(securityContext.getAuthentication()).thenReturn(authentication);
            when(authentication.getPrincipal()).thenReturn(userPrincipal);

            // When
            TournamentResponse response = tournamentService.updateTournament(1L, updateRequest);

            // Then
            assertThat(response).isNotNull();
            verify(tournamentRepository).save(any(Tournament.class));
        }
    }

    @Test
    void deleteTournament_Success() {
        // Given
        when(tournamentRepository.findById(1L)).thenReturn(Optional.of(tournament));
        when(userPrincipal.getId()).thenReturn(adminUser.getId());
        when(userRepository.findById(adminUser.getId())).thenReturn(Optional.of(adminUser));
        when(tournamentRepository.countParticipants(1L)).thenReturn(0L);

        try (MockedStatic<SecurityContextHolder> mockedSecurityContext = mockStatic(SecurityContextHolder.class)) {
            mockedSecurityContext.when(SecurityContextHolder::getContext).thenReturn(securityContext);
            when(securityContext.getAuthentication()).thenReturn(authentication);
            when(authentication.getPrincipal()).thenReturn(userPrincipal);

            // When
            tournamentService.deleteTournament(1L);

            // Then
            verify(tournamentRepository).delete(tournament);
        }
    }

    @Test
    void deleteTournament_WithParticipants_ThrowsException() {
        // Given
        when(tournamentRepository.findById(1L)).thenReturn(Optional.of(tournament));
        when(userPrincipal.getId()).thenReturn(adminUser.getId());
        when(userRepository.findById(adminUser.getId())).thenReturn(Optional.of(adminUser));
        when(tournamentRepository.countParticipants(1L)).thenReturn(5L);

        try (MockedStatic<SecurityContextHolder> mockedSecurityContext = mockStatic(SecurityContextHolder.class)) {
            mockedSecurityContext.when(SecurityContextHolder::getContext).thenReturn(securityContext);
            when(securityContext.getAuthentication()).thenReturn(authentication);
            when(authentication.getPrincipal()).thenReturn(userPrincipal);

            // When & Then
            assertThatThrownBy(() -> tournamentService.deleteTournament(1L))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessageContaining("Cannot delete tournament with existing participants");
        }
    }

    @Test
    void getTournamentsByStatus_UpcomingTournaments() {
        // Given
        List<Tournament> upcomingTournaments = List.of(tournament);
        when(tournamentRepository.findUpcomingTournaments(any(LocalDate.class))).thenReturn(upcomingTournaments);
        when(tournamentRepository.countParticipants(anyLong())).thenReturn(0L);
        when(tournamentRepository.getAverageScore(anyLong())).thenReturn(null);
        when(tournamentRepository.countLikes(anyLong())).thenReturn(2L);

        // When
        List<TournamentResponse> responses = tournamentService.getTournamentsByStatus(TournamentStatus.UPCOMING);

        // Then
        assertThat(responses).hasSize(1);
        assertThat(responses.get(0).getStatus()).isEqualTo(TournamentStatus.UPCOMING);
        verify(tournamentRepository).findUpcomingTournaments(any(LocalDate.class));
    }

    @Test
    void getTournamentsByCategory_Success() {
        // Given
        List<Tournament> scienceTournaments = List.of(tournament);
        when(tournamentRepository.findByCategory("science")).thenReturn(scienceTournaments);
        when(tournamentRepository.countParticipants(anyLong())).thenReturn(8L);
        when(tournamentRepository.getAverageScore(anyLong())).thenReturn(72.3);
        when(tournamentRepository.countLikes(anyLong())).thenReturn(4L);

        // When
        List<TournamentResponse> responses = tournamentService.getTournamentsByCategory("science");

        // Then
        assertThat(responses).hasSize(1);
        assertThat(responses.get(0).getCategory()).isEqualTo("science");
        assertThat(responses.get(0).getParticipantCount()).isEqualTo(8L);
    }

    @Test
    void getTournamentsByDifficulty_Success() {
        // Given
        List<Tournament> mediumTournaments = List.of(tournament);
        when(tournamentRepository.findByDifficulty("medium")).thenReturn(mediumTournaments);
        when(tournamentRepository.countParticipants(anyLong())).thenReturn(12L);
        when(tournamentRepository.getAverageScore(anyLong())).thenReturn(68.7);
        when(tournamentRepository.countLikes(anyLong())).thenReturn(7L);

        // When
        List<TournamentResponse> responses = tournamentService.getTournamentsByDifficulty("medium");

        // Then
        assertThat(responses).hasSize(1);
        assertThat(responses.get(0).getDifficulty()).isEqualTo("medium");
        assertThat(responses.get(0).getParticipantCount()).isEqualTo(12L);
    }

    @Test
    void existsById_TournamentExists_ReturnsTrue() {
        // Given
        when(tournamentRepository.existsById(1L)).thenReturn(true);

        // When
        boolean exists = tournamentService.existsById(1L);

        // Then
        assertThat(exists).isTrue();
    }

    @Test
    void existsById_TournamentDoesNotExist_ReturnsFalse() {
        // Given
        when(tournamentRepository.existsById(999L)).thenReturn(false);

        // When
        boolean exists = tournamentService.existsById(999L);

        // Then
        assertThat(exists).isFalse();
    }

    @Test
    void getTotalTournamentCount_Success() {
        // Given
        when(tournamentRepository.count()).thenReturn(15L);

        // When
        long count = tournamentService.getTotalTournamentCount();

        // Then
        assertThat(count).isEqualTo(15L);
    }
}