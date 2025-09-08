            when(securityContext.getAuthentication()).thenReturn(authentication);
            when(authentication.getPrincipal()).thenReturn(userPrincipal);

            // When & Then
            assertThatThrownBy(() -> tournamentService.createTournament(createRequest))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessageContaining("Only admin users can create tournaments");
        }
    }

    @Test
    void getAllTournaments_Success() {
        // Given
        List<Tournament> tournaments = List.of(tournament);
        when(tournamentRepository.findAll(any())).thenReturn(tournaments);
        when(tournamentRepository.countParticipants(anyLong())).thenReturn(5L);
        when(tournamentRepository.getAverageScore(anyLong())).thenReturn(75.5);
        when(tournamentRepository.countLikes(anyLong())).thenReturn(3L);

        // When
        List<TournamentResponse> responses = tournamentService.getAllTournaments();

        // Then
        assertThat(responses).hasSize(1);
        assertThat(responses.get(0).getName()).isEqualTo(tournament.getName());
        assertThat(responses.get(0).getParticipantCount()).isEqualTo(5L);
        assertThat(responses.get(0).getAverageScore()).isEqualTo(75.5);
        assertThat(responses.get(0).getLikeCount()).isEqualTo(3L);
    }

    @Test
    void getTournamentById_Success() {
        // Given
        when(tournamentRepository.findById(1L)).thenReturn(Optional.of(tournament));
        when(tournamentRepository.countParticipants(1L)).thenReturn(10L);
        when(tournamentRepository.getAverageScore(1L)).thenReturn(80.0);
        when(tournamentRepository.countLikes(1L)).thenReturn(5L);

        // When
        TournamentResponse response = tournamentService.getTournamentById(1L);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getName()).isEqualTo(tournament.getName());
        assertThat(response.getParticipantCount()).isEqualTo(10L);
    }

    @Test
    void getTournamentById_NotFound_ThrowsException() {
        // Given
        when(tournamentRepository.findById(999L)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> tournamentService.getTournamentById(999L))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Tournament not found with id: 999");
    }

    @Test
    void updateTournament_Success() {
        // Given
        TournamentUpdateRequest updateRequest = new TournamentUpdateRequest();
        updateRequest.setName("Updated Tournament Name");
        updateRequest.setStartDate(LocalDate.now().plusDays(3));
        updateRequest.setEndDate(LocalDate.now().plusDays(9));

        when(tournamentRepository.findById(1L)).thenReturn(Optional.of(tournament));
        when(userPrincipal.getId()).thenReturn(adminUser.getId());
        when(userRepository.findById(adminUser.getId())).thenReturn(Optional.of(adminUser));
        when(tournamentRepository.save(any(Tournament.class))).thenReturn(tournament);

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