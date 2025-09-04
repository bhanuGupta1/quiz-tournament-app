package com.quiztournament.quiz_backend.dto;

import com.quiztournament.quiz_backend.entity.Tournament;
import com.quiztournament.quiz_backend.entity.TournamentStatus;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * DTO for tournament response data
 * Contains all tournament information for API responses
 */
public class TournamentResponse {

    private Long id;
    private String name;
    private String category;
    private String difficulty;
    private LocalDate startDate;
    private LocalDate endDate;
    private Double minPassingScore;
    private TournamentStatus status;
    private String createdBy;
    private Long createdById;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Statistics fields
    private Long participantCount;
    private Double averageScore;
    private Long likeCount;

    // Constructors
    public TournamentResponse() {}

    public TournamentResponse(Tournament tournament) {
        this.id = tournament.getId();
        this.name = tournament.getName();
        this.category = tournament.getCategory();
        this.difficulty = tournament.getDifficulty();
        this.startDate = tournament.getStartDate();
        this.endDate = tournament.getEndDate();
        this.minPassingScore = tournament.getMinPassingScore();
        this.status = tournament.getStatus();
        this.createdAt = tournament.getCreatedAt();
        this.updatedAt = tournament.getUpdatedAt();

        if (tournament.getCreatedBy() != null) {
            this.createdBy = tournament.getCreatedBy().getUsername();
            this.createdById = tournament.getCreatedBy().getId();
        }
    }

    // Factory method with statistics
    public static TournamentResponse withStatistics(Tournament tournament,
                                                    Long participantCount,
                                                    Double averageScore,
                                                    Long likeCount) {
        TournamentResponse response = new TournamentResponse(tournament);
        response.setParticipantCount(participantCount);
        response.setAverageScore(averageScore);
        response.setLikeCount(likeCount);
        return response;
