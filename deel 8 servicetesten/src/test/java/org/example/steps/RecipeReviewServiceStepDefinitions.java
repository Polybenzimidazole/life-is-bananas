package org.example.steps;

import io.cucumber.datatable.DataTable;
import io.cucumber.java.Before;
import io.cucumber.java.nl.Als;
import io.cucumber.java.nl.Dan;
import io.cucumber.java.nl.Gegeven;
import org.example.dao.RecipeReviewRepository;
import org.example.domain.RecipeReview;
import org.example.service.RecipeReviewService;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.*;

public class RecipeReviewServiceStepDefinitions {

    @Autowired
    private RecipeReviewService reviewService;

    @Autowired
    private RecipeReviewRepository reviewRepository;

    private final Map<String, Integer> reviewIds = new HashMap<>();
    private RecipeReview lastReview;
    private List<RecipeReview> lastReviews;

    @Before("@review")
    public void resetReviews() {
        reviewRepository.deleteAll();
        reviewIds.clear();
        lastReview = null;
        lastReviews = null;
    }

    @Gegeven("er zijn geen beoordelingen")
    public void erZijnGeenBeoordelingen() {
        assertThat(reviewRepository.count()).isZero();
    }

    @Gegeven("de volgende beoordelingen bestaan")
    public void deVolgendeBeoordelingenBestaan(DataTable table) {
        for (Map<String, String> row : table.asMaps()) {
            RecipeReview review = new RecipeReview(row.get("naam"), row.get("beschrijving"));
            review.setReviewSummary(row.get("samenvatting"));
            review.setScoreOutOfTen(Integer.parseInt(row.get("score")));
            review.setImprovements(row.get("verbeteringen"));
            RecipeReview stored = reviewRepository.save(review);
            reviewIds.put(stored.getRecipeName(), stored.getId());
        }
        assertThat(reviewRepository.count()).isEqualTo(reviewIds.size());
    }

    @Gegeven("er bestaat geen beoordeling met id {int}")
    public void erBestaatGeenBeoordeling(int id) {
        assertThat(reviewRepository.existsById(id)).isFalse();
    }

    @Als("ik het recept {string} met beschrijving {string} laat beoordelen")
    public void ikLaatEenReceptBeoordelen(String name, String description) {
        assertThat(System.getenv("SPRING_AI_OPENAI_API_KEY"))
                .as("Stel SPRING_AI_OPENAI_API_KEY in en herstart IntelliJ")
                .isNotBlank();
        lastReview = reviewService.analyzeAndSaveReview(new RecipeReview(name, description));
    }

    @Als("ik de beoordeling van {string} opzoek")
    public void ikZoekEenBeoordelingOp(String name) {
        Integer id = reviewIds.get(name);
        assertThat(id).isNotNull();
        lastReview = reviewService.getReview(id);
        assertThat(lastReview).isNotNull();
        assertThat(lastReview.getId()).isEqualTo(id);
    }

    @Als("ik een beoordeling met id {int} opzoek")
    public void ikZoekEenBeoordelingOpMetId(int id) {
        lastReview = reviewService.getReview(id);
    }

    @Als("ik alle beoordelingen opvraag")
    public void ikVraagAlleBeoordelingenOp() {
        lastReviews = reviewService.getAllReviews();
    }

    @Dan("krijg ik een beoordeling voor {string} met beschrijving {string}")
    public void krijgIkEenBeoordeling(String name, String description) {
        assertThat(lastReview).isNotNull();
        assertThat(lastReview.getRecipeName()).isEqualTo(name);
        assertThat(lastReview.getRecipeDescription()).isEqualTo(description);
    }

    @Dan("bevat de beoordeling samenvatting {string}, score {int} en verbeteringen {string}")
    public void bevatDeBeoordeling(String summary, int score, String improvements) {
        assertThat(lastReview).isNotNull();
        assertThat(lastReview.getReviewSummary()).isEqualTo(summary);
        assertThat(lastReview.getScoreOutOfTen()).isEqualTo(score);
        assertThat(lastReview.getImprovements()).isEqualTo(improvements);
    }

    @Dan("is de beoordeling opgeslagen met een geldig id")
    public void isDeBeoordelingOpgeslagen() {
        assertThat(lastReview).isNotNull();
        assertThat(lastReview.getId()).isPositive();
        RecipeReview stored = reviewRepository.findById(lastReview.getId()).orElseThrow();
        assertThat(stored).usingRecursiveComparison().isEqualTo(lastReview);
    }

    @Dan("is het aantal opgeslagen beoordelingen {int}")
    public void isHetAantalOpgeslagenBeoordelingen(int count) {
        assertThat(reviewRepository.count()).isEqualTo(count);
    }

    @Dan("krijg ik geen beoordeling terug")
    public void krijgIkGeenBeoordeling() {
        assertThat(lastReview).isNull();
    }

    @Dan("krijg ik een lege beoordelingenlijst")
    public void krijgIkEenLegeBeoordelingenlijst() {
        assertThat(lastReviews).isEmpty();
    }

    @Dan("krijg ik de volgende beoordelingen terug")
    public void krijgIkDeVolgendeBeoordelingen(DataTable table) {
        var expected = table.asMaps().stream().map(row -> tuple(
                row.get("naam"), row.get("beschrijving"), row.get("samenvatting"),
                Integer.parseInt(row.get("score")), row.get("verbeteringen"))).toList();
        assertThat(lastReviews).extracting(RecipeReview::getRecipeName,
                RecipeReview::getRecipeDescription, RecipeReview::getReviewSummary,
                RecipeReview::getScoreOutOfTen, RecipeReview::getImprovements)
                .containsExactlyInAnyOrderElementsOf(expected);
    }

    @Dan("bevat de beoordeling een samenvatting, een score tussen 1 en 10 en verbeteringen")
    public void bevatDeBeoordelingGeldigeGegevens() {
        assertThat(lastReview).isNotNull();
        assertThat(lastReview.getReviewSummary()).isNotBlank();
        assertThat(lastReview.getScoreOutOfTen()).isBetween(1, 10);
        assertThat(lastReview.getImprovements()).isNotBlank();
    }

    @Dan("kan ik de opgeslagen beoordeling via de service terugvinden")
    public void kanIkDeOpgeslagenBeoordelingTerugvinden() {
        assertThat(reviewService.getReview(lastReview.getId()))
                .usingRecursiveComparison().isEqualTo(lastReview);
        assertThat(reviewService.getAllReviews()).extracting(RecipeReview::getId)
                .contains(lastReview.getId());
    }
}
