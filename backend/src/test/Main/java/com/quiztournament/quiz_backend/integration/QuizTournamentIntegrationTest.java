        mockMvc.perform(post("/api/tournaments/" + tournamentId + "/like")
                        .header("Authorization", "Bearer " + playerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.userLiked").value(true));

        // Step 6: Check like status
        mockMvc.perform(get("/api/tournaments/" + tournamentId + "/like-status")
                        .header("Authorization", "Bearer " + playerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userLiked").value(true))
                .andExpect(jsonPath("$.totalLikes").value(1));

        // Step 7: Player starts quiz participation
        mockMvc.perform(post("/api/participation/tournaments/" + tournamentId + "/start")
                        .header("Authorization", "Bearer " + playerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.tournamentName").value("Integration Test Tournament"));

        // Step 8: Player gets tournament questions
        mockMvc.perform(get("/api/tournaments/" + tournamentId + "/questions")
                        .header("Authorization", "Bearer " + playerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.totalQuestions").value(10))
                .andExpect(jsonPath("$.questions").isArray());

        // Step 9: Player views quiz history (should be empty before completion)
        mockMvc.perform(get("/api/participation/my-quiz-history")
                        .header("Authorization", "Bearer " + playerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.totalParticipated").value(0));

        // Step 10: Admin views tournament statistics
        mockMvc.perform(get("/api/participation/tournaments/" + tournamentId + "/statistics")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.statistics.totalParticipants").value(0));

        // Step 11: Check most popular tournaments
        mockMvc.perform(get("/api/tournaments/popular?limit=5")
                        .header("Authorization", "Bearer " + playerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.popularTournaments").isArray())
                .andExpect(jsonPath("$.popularTournaments[0].likeCount").value(1));

        // Step 12: Admin gets all tournaments
        mockMvc.perform(get("/api/tournaments")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.count").value(1))
                .andExpect(jsonPath("$.tournaments[0].name").value("Integration Test Tournament"));
    }

    @Test
    void passwordResetWorkflow() throws Exception {
        // Step 1: Create a player for password reset test
        RegisterRequest playerRegister = new RegisterRequest();
        playerRegister.setUsername("resetplayer");
        playerRegister.setFirstName("Reset");
        playerRegister.setLastName("Player");
        playerRegister.setEmail("reset@test.com");
        playerRegister.setPassword("oldpassword");

        mockMvc.perform(post("/api/auth/register/player")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(playerRegister)))
                .andExpect(status().isOk());

        // Step 2: Request password reset
        Map<String, String> resetRequest = Map.of("email", "reset@test.com");

        mockMvc.perform(post("/api/auth/forgot-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(resetRequest)))
                .andExpect(status().isOk())
                .andExpected(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").exists());

        // Note: In a real integration test, you would need to:
        // 1. Extract the reset token from logs or email service mock
        // 2. Verify the token
        // 3. Reset the password
        // 4. Login with new password
        // For this example, we're just testing the request is accepted
    }

    @Test
    void unauthorizedAccessTest() throws Exception {
        // Test admin endpoints without authentication
        mockMvc.perform(get("/api/tournaments"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(post("/api/tournaments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isUnauthorized());

        // Test player endpoints without authentication
        mockMvc.perform(get("/api/participation/my-quiz-history"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(post("/api/tournaments/1/like"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void healthCheckEndpoints() throws Exception {
        // Test various health check endpoints
        mockMvc.perform(get("/api/auth/test"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Authentication service is working"));

        mockMvc.perform(get("/api/tournaments/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Tournament service is running"));

        mockMvc.perform(get("/api/tournaments/questions/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Question service is running"));

        mockMvc.perform(get("/api/participation/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Quiz Participation service is running"));
    }

    @Test
    void apiDocumentationAccessible() throws Exception {
        // Test that Swagger UI is accessible
        mockMvc.perform(get("/swagger-ui/index.html"))
                .andExpect(status().isOk());

        // Test that OpenAPI JSON is accessible
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON));
    }
}