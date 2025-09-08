        // Given
        when(userRepository.findByUsername("admin")).thenReturn(Optional.of(adminUser));

        // When
        Optional<User> result = authService.findUserByUsernameOrEmail("admin");

        // Then
        assertThat(result).isPresent();
        assertThat(result.get().getUsername()).isEqualTo("admin");
    }

    @Test
    void findUserByUsernameOrEmail_FoundByEmail() {
        // Given
        when(userRepository.findByUsername("admin@test.com")).thenReturn(Optional.empty());
        when(userRepository.findByEmail("admin@test.com")).thenReturn(Optional.of(adminUser));

        // When
        Optional<User> result = authService.findUserByUsernameOrEmail("admin@test.com");

        // Then
        assertThat(result).isPresent();
        assertThat(result.get().getEmail()).isEqualTo("admin@test.com");
    }

    @Test
    void findUserByUsernameOrEmail_NotFound() {
        // Given
        when(userRepository.findByUsername("nonexistent")).thenReturn(Optional.empty());
        when(userRepository.findByEmail("nonexistent")).thenReturn(Optional.empty());

        // When
        Optional<User> result = authService.findUserByUsernameOrEmail("nonexistent");

        // Then
        assertThat(result).isEmpty();
    }

    @Test
    void isPasswordValid_CorrectPassword_ReturnsTrue() {
        // Given
        when(passwordEncoder.matches("plainPassword", "encodedPassword")).thenReturn(true);

        // When
        boolean result = authService.isPasswordValid(adminUser, "plainPassword");

        // Then
        assertThat(result).isTrue();
    }

    @Test
    void isPasswordValid_IncorrectPassword_ReturnsFalse() {
        // Given
        when(passwordEncoder.matches("wrongPassword", "encodedPassword")).thenReturn(false);

        // When
        boolean result = authService.isPasswordValid(adminUser, "wrongPassword");

        // Then
        assertThat(result).isFalse();
    }

    @Test
    void updatePassword_Success() {
        // Given
        String newPassword = "newPassword";
        String encodedNewPassword = "encodedNewPassword";

        when(passwordEncoder.encode(newPassword)).thenReturn(encodedNewPassword);
        when(userRepository.save(adminUser)).thenReturn(adminUser);

        // When
        authService.updatePassword(adminUser, newPassword);

        // Then
        verify(passwordEncoder).encode(newPassword);
        verify(userRepository).save(adminUser);
    }
}