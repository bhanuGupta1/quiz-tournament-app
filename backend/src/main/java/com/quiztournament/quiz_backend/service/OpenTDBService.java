package com.quiztournament.quiz_backend.service;

import com.quiztournament.quiz_backend.dto.OpenTDBResponse;
import com.quiztournament.quiz_backend.dto.OpenTDBQuestion;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.beans.factory.annotation.Value;

import java.util.List;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * Service for integrating with OpenTDB (Open Trivia Database) API
 * Handles fetching questions from external API with error handling and fallback
 */
@Service
public class OpenTDBService {

    private static final String OPENTDB_BASE_URL = "https://opentdb.com/api.php";
    private static final int DEFAULT_QUESTION_COUNT = 10;
    private static final int MAX_RETRIES = 3;

    @Autowired
    private RestTemplate restTemplate;

    // Category mapping from our system to OpenTDB categories
    private static final Map<String, String> CATEGORY_MAPPING = new HashMap<>();
    static {
        CATEGORY_MAPPING.put("science", "17"); // Science & Nature
        CATEGORY_MAPPING.put("history", "23"); // History
        CATEGORY_MAPPING.put("sports", "21"); // Sports
        CATEGORY_MAPPING.put("geography", "22"); // Geography
        CATEGORY_MAPPING.put("entertainment", "11"); // Entertainment: Film
        CATEGORY_MAPPING.put("general", "9"); // General Knowledge
        CATEGORY_MAPPING.put("mathematics", "19"); // Science: Mathematics
        CATEGORY_MAPPING.put("computer", "18"); // Science: Computers
        CATEGORY_MAPPING.put("music", "12"); // Entertainment: Music
        CATEGORY_MAPPING.put("literature", "10"); // Entertainment: Books
    }

    /**
     * Fetch questions from OpenTDB API for a tournament
     * @param category Tournament category
     * @param difficulty Tournament difficulty
     * @param amount Number of questions to fetch (default 10)
     * @return List of questions from OpenTDB
     */
    public List<OpenTDBQuestion> fetchQuestions(String category, String difficulty, int amount) {
        try {
            String url = buildApiUrl(category, difficulty, amount);

            for (int attempt = 1; attempt <= MAX_RETRIES; attempt++) {
                try {
                    OpenTDBResponse response = restTemplate.getForObject(url, OpenTDBResponse.class);

                    if (response != null && response.isSuccessful() && response.getResults() != null) {
                        List<OpenTDBQuestion> questions = response.getResults();

                        // Validate we have enough questions
                        if (questions.size() >= amount) {
                            return questions.subList(0, amount);
                        } else if (questions.size() > 0) {
                            // Fill remaining questions with general knowledge
                            return fillWithGeneralQuestions(questions, amount, difficulty);
                        }
                    } else if (response != null) {
                        System.err.println("OpenTDB API Error: " + response.getResponseMessage());

                        // If not enough questions for specific category, try general knowledge
                        if (response.getResponseCode() == 1 && !isGeneralCategory(category)) {
