package org.example.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.dao.RecipeReviewRepository;
import org.example.domain.RecipeReview;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

@Service
public class RecipeReviewServiceImpl implements RecipeReviewService {

    @Autowired
    private RecipeReviewRepository recipeReviewRepository;

    private final RestClient restClient;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public RecipeReviewServiceImpl(
            @Value("${spring.ai.openai.api-key:YOUR_API_KEY}") String apiKey,
            @Value("${openai.base.url:https://api.openai.com/v1}") String baseUrl) {
        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .defaultHeader("Authorization", "Bearer " + apiKey)
                .build();
    }

    @Override
    public RecipeReview analyzeAndSaveReview(RecipeReview reviewInput) {
        // 1. Build OpenAI System & User prompts
        String systemPrompt = """
            You are an expert bio-engineer reviewing food recipes for 'Life is Bananas'.
            Analyze the given recipe name and description, and respond with ONLY a JSON object containing:
            - "reviewSummary": brief executive summary
            - "scoreOutOfTen": integer score from 1 to 10
          - "improvements": suggested recipe improvements as a non-empty JSON string, not an array or object, maximum 1000 characters
            - "bioEngineerAdvice": technical advice for production
            """;

        String userPrompt = String.format("Recipe Name: %s\nDescription: %s",
                reviewInput.getRecipeName(), reviewInput.getRecipeDescription());

        Map<String, Object> payload = Map.of(
                "model", "gpt-4o-mini",
                "messages", List.of(
                        Map.of("role", "system", "content", systemPrompt),
                        Map.of("role", "user", "content", userPrompt)
                ),
                "response_format", Map.of("type", "json_object")
        );

        // 2. Call OpenAI REST API
        Map<?, ?> openAiResponse = restClient.post()
                .uri("/chat/completions")
                .contentType(MediaType.APPLICATION_JSON)
                .body(payload)
                .retrieve()
                .body(Map.class);

        // 3. Extract JSON content string from response
        List<?> choices = (List<?>) openAiResponse.get("choices");
        Map<?, ?> firstChoice = (Map<?, ?>) choices.get(0);
        Map<?, ?> message = (Map<?, ?>) firstChoice.get("message");
        String contentJson = (String) message.get("content");

        // 4. Map JSON directly into the existing domain entity fields
        try {
            JsonNode rootNode = objectMapper.readTree(contentJson);
            reviewInput.setReviewSummary(rootNode.path("reviewSummary").asText());
            reviewInput.setScoreOutOfTen(rootNode.path("scoreOutOfTen").asInt());
            JsonNode improvements = rootNode.path("improvements");

            reviewInput.setImprovements(
                    improvements.isContainerNode() && !improvements.isEmpty()
                            ? improvements.toString()
                            : improvements.asText("")
            );
        } catch (Exception e) {
            throw new RuntimeException("Error parsing OpenAI JSON response", e);
        }

        // 5. Save to MySQL via DAO and return
        return recipeReviewRepository.save(reviewInput);
    }

    @Override
    public RecipeReview getReview(int id) {
        return recipeReviewRepository.findById(id).orElse(null);
    }

    @Override
    public List<RecipeReview> getAllReviews() {
        return recipeReviewRepository.findAll();
    }
}
