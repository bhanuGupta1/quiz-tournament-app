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