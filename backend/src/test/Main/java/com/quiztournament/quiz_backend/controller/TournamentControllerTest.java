
        // When & Then
        mockMvc.perform(get("/api/tournaments/my-tournaments"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.tournaments").isArray())
                .andExpect(jsonPath("$.tournaments[0].id").value(1L))
                .andExpect(jsonPath("$.count").value(1));

        verify(tournamentService).getMyTournaments();
    }

    @Test
    @WithMockUser(roles = "USER")
    void getTournamentsByCategory_Success() throws Exception {
        // Given
        List<TournamentResponse> scienceTournaments = List.of(tournamentResponse);
        when(tournamentService.getTournamentsByCategory("science")).thenReturn(scienceTournaments);

        // When & Then
        mockMvc.perform(get("/api/tournaments/category/science"))
                .andExpected(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.tournaments").isArray())
                .andExpect(jsonPath("$.category").value("science"))
                .andExpect(jsonPath("$.count").value(1));

        verify(tournamentService).getTournamentsByCategory("science");
    }

    @Test
    @WithMockUser(roles = "USER")
    void getTournamentsByDifficulty_Success() throws Exception {
        // Given
        List<TournamentResponse> mediumTournaments = List.of(tournamentResponse);
        when(tournamentService.getTournamentsByDifficulty("medium")).thenReturn(mediumTournaments);

        // When & Then
        mockMvc.perform(get("/api/tournaments/difficulty/medium"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.tournaments").isArray())
                .andExpect(jsonPath("$.difficulty").value("medium"))
                .andExpect(jsonPath("$.count").value(1));

        verify(tournamentService).getTournamentsByDifficulty("medium");
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void getTournamentStatistics_Success() throws Exception {
        // Given
        when(tournamentService.getTotalTournamentCount()).thenReturn(5L);
        when(tournamentService.getTournamentsByStatus(TournamentStatus.UPCOMING)).thenReturn(List.of(tournamentResponse));
        when(tournamentService.getTournamentsByStatus(TournamentStatus.ONGOING)).thenReturn(List.of());
        when(tournamentService.getTournamentsByStatus(TournamentStatus.PAST)).thenReturn(List.of());

        // When & Then
        mockMvc.perform(get("/api/tournaments/statistics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.totalTournaments").value(5L))
                .andExpect(jsonPath("$.upcomingCount").value(1))
                .andExpect(jsonPath("$.ongoingCount").value(0))
                .andExpect(jsonPath("$.pastCount").value(0));

        verify(tournamentService).getTotalTournamentCount();
        verify(tournamentService, times(3)).getTournamentsByStatus(any(TournamentStatus.class));
    }

    @Test
    void healthCheck_Success() throws Exception {
        // When & Then
        mockMvc.perform(get("/api/tournaments/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Tournament service is running"));
    }
}