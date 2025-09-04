package com.quiztournament.quiz_backend.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import java.util.ArrayList;
import java.util.Collections;

/**
 * DTO for individual question from OpenTDB API
 * Represents a single quiz question with answers
 */
public class OpenTDBQuestion {

    @JsonProperty("category")
    private String category;

    @JsonProperty("type")
    private String type; // "multiple" or "boolean"

    @JsonProperty("difficulty")
    private String difficulty; // "easy", "medium", "hard"

    @JsonProperty("question")
    private String question;

    @JsonProperty("correct_answer")
    private String correctAnswer;

    @JsonProperty("incorrect_answers")
    private List<String> incorrectAnswers;

    // Constructors
    public OpenTDBQuestion() {
        this.incorrectAnswers = new ArrayList<>();
    }

    public OpenTDBQuestion(String category, String type, String difficulty,
                           String question, String correctAnswer, List<String> incorrectAnswers) {
        this.category = category;
        this.type = type;
        this.difficulty = difficulty;
        this.question = question;
        this.correctAnswer = correctAnswer;
        this.incorrectAnswers = incorrectAnswers != null ? incorrectAnswers : new ArrayList<>();
    }

    // Getters and Setters
    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(String difficulty) {
        this.difficulty = difficulty;
    }

    public String getQuestion() {
        return question;
    }

    public void setQuestion(String question) {
        this.question = question;
    }

    public String getCorrectAnswer() {
        return correctAnswer;
    }

    public void setCorrectAnswer(String correctAnswer) {
        this.correctAnswer = correctAnswer;
