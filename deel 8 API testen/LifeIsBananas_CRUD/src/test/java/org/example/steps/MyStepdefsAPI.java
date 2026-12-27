package org.example.steps;

import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.example.domain.Recipe;
import org.example.domain.RecipeReview;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public class MyStepdefsAPI {

    @Autowired
    private WebTestClient webTestClient;

    private String theUrl;
    private String theRequestData;
    private WebTestClient.ResponseSpec responseSpec;

    private Recipe returnedRecipe;
    private List<Recipe> returnedRecipes;
    private RecipeReview returnedReview;
    private List<RecipeReview> returnedReviews;

    @Given("a request url {string}")
    public void aRequestUrl(String url) {
        this.theUrl = url;
    }

    @And("a request json payload")
    public void aRequestJsonPayload(String jsonPayload) {
        this.theRequestData = jsonPayload;
    }

    @When("the request sends GET")
    public void the_request_sends_get() {
        this.returnedRecipe = null;
        this.returnedReview = null;
        this.responseSpec = webTestClient.get()
                .uri(this.theUrl)
                .exchange();
    }

    @When("the request sends POST")
    public void the_request_sends_post() {
        this.returnedRecipe = null;
        this.returnedReview = null;
        this.responseSpec = webTestClient.post()
                .uri(this.theUrl)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(this.theRequestData)
                .exchange();
    }

    @When("the request sends DELETE")
    public void the_request_sends_delete() {
        this.returnedRecipe = null;
        this.returnedReview = null;
        this.responseSpec = webTestClient.delete()
                .uri(this.theUrl)
                .exchange();
    }

    @Then("the response status is {string}")
    public void the_response_status_is(String httpStatus) {
        switch (httpStatus) {
            case "200 OK":
                this.responseSpec.expectStatus().isOk();
                break;
            case "201 Created":
                this.responseSpec.expectStatus().isCreated();
                break;
            case "204 No Content":
                this.responseSpec.expectStatus().isNoContent();
                break;
            case "400 Bad Request":
                this.responseSpec.expectStatus().isBadRequest();
                break;
            case "404 Not Found":
                this.responseSpec.expectStatus().isNotFound();
                break;
            default:
                throw new IllegalArgumentException("Onbekende HTTP status: " + httpStatus);
        }
    }

    // --- Validaties voor RecipeController ---
    @And("the returned recipe has name {string}")
    public void the_returned_recipe_has_name(String expectedName) {
        if (this.returnedRecipe == null) {
            this.returnedRecipe = this.responseSpec
                    .returnResult(Recipe.class)
                    .getResponseBody()
                    .blockFirst();
        }
        assertThat(this.returnedRecipe).isNotNull();
        assertThat(this.returnedRecipe.getName()).isEqualTo(expectedName);
    }

    @And("the response json contains a list of recipes")
    public void the_response_json_contains_a_list_of_recipes() {
        this.returnedRecipes = this.responseSpec
                .returnResult(Recipe.class)
                .getResponseBody()
                .collectList()
                .block();

        assertThat(this.returnedRecipes).isNotNull();
        assertThat(this.returnedRecipes.size()).isGreaterThanOrEqualTo(0);
    }

    @And("the response json contains the details of a Recipe object")
    public void the_response_json_contains_the_details_of_a_recipe_object() {
        if (this.returnedRecipe == null) {
            this.returnedRecipe = this.responseSpec
                    .returnResult(Recipe.class)
                    .getResponseBody()
                    .blockFirst();
        }
        assertThat(this.returnedRecipe).isNotNull();
    }

    // --- Validaties voor RecipeReviewController (AI) ---
    @And("the returned review has recipe name {string}")
    public void the_returned_review_has_recipe_name(String expectedRecipeName) {
        if (this.returnedReview == null) {
            this.returnedReview = this.responseSpec
                    .returnResult(RecipeReview.class)
                    .getResponseBody()
                    .blockFirst();
        }
        assertThat(this.returnedReview).isNotNull();
        assertThat(this.returnedReview.getRecipeName()).isEqualTo(expectedRecipeName);
    }

    @And("the returned review has a valid score and summary")
    public void the_returned_review_has_a_valid_score_and_summary() {
        if (this.returnedReview == null) {
            this.returnedReview = this.responseSpec
                    .returnResult(RecipeReview.class)
                    .getResponseBody()
                    .blockFirst();
        }
        assertThat(this.returnedReview).isNotNull();
        assertThat(this.returnedReview.getScoreOutOfTen()).isBetween(1, 10);
        assertThat(this.returnedReview.getReviewSummary()).isNotBlank();
        assertThat(this.returnedReview.getImprovements()).isNotBlank();
    }

    @And("the response json contains the details of a RecipeReview object")
    public void the_response_json_contains_the_details_of_a_recipe_review_object() {
        if (this.returnedReview == null) {
            this.returnedReview = this.responseSpec
                    .returnResult(RecipeReview.class)
                    .getResponseBody()
                    .blockFirst();
        }
        assertThat(this.returnedReview).isNotNull();
        assertThat(this.returnedReview.getRecipeName()).isNotBlank();
    }

    @And("the response json contains a list of recipe reviews")
    public void the_response_json_contains_a_list_of_recipe_reviews() {
        this.returnedReviews = this.responseSpec
                .returnResult(RecipeReview.class)
                .getResponseBody()
                .collectList()
                .block();

        assertThat(this.returnedReviews).isNotNull();
        assertThat(this.returnedReviews.size()).isGreaterThanOrEqualTo(0);
    }
}