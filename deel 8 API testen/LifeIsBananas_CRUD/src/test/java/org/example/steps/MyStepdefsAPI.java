package org.example.steps;

import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.example.dao.RecipeReviewRepository;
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

    @Autowired
    private RecipeReviewRepository recipeReviewRepository;

    private Integer savedId;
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
        this.responseSpec = webTestClient.get()
                .uri(this.theUrl)
                .exchange();
    }

    @When("the request sends POST")
    public void the_request_sends_post() {
        this.responseSpec = webTestClient.post()
                .uri(this.theUrl)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(this.theRequestData)
                .exchange();
    }

    @When("the request sends PUT")
    public void the_request_sends_put() {
        this.responseSpec = webTestClient.put()
                .uri(this.theUrl)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(this.theRequestData)
                .exchange();
    }

    @When("the request sends DELETE")
    public void the_request_sends_delete() {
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
        this.returnedRecipe = this.responseSpec
                .returnResult(Recipe.class)
                .getResponseBody()
                .blockFirst();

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
        this.returnedRecipe = this.responseSpec
                .returnResult(Recipe.class)
                .getResponseBody()
                .blockFirst();

        assertThat(this.returnedRecipe).isNotNull();
    }

    // --- Validaties voor RecipeReviewController (AI) ---
    @And("the returned review has recipe name {string}")
    public void the_returned_review_has_recipe_name(String expectedRecipeName) {
        this.returnedReview = this.responseSpec
                .returnResult(RecipeReview.class)
                .getResponseBody()
                .blockFirst();

        assertThat(this.returnedReview).isNotNull();
        assertThat(this.returnedReview.getRecipeName()).isEqualTo(expectedRecipeName);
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

    @Given("a recipe exists with name {string} and description {string}")
    public void a_recipe_exists(String name, String description) {
        Recipe recipe = webTestClient.post()
                .uri("/recipes/add")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(new Recipe(name, description))
                .exchange()
                .expectStatus().isOk()
                .expectBody(Recipe.class)
                .returnResult().getResponseBody();

        assertThat(recipe).isNotNull();
        assertThat(recipe.getId()).isPositive();
        assertThat(recipe.getName()).isEqualTo(name);
        assertThat(recipe.getDescription()).isEqualTo(description);
        this.savedId = recipe.getId();
    }

    @Given("a request url {string} with the saved id")
    public void a_request_url_with_the_saved_id(String url) {
        assertThat(this.savedId).isNotNull();
        this.theUrl = url + this.savedId;
    }

    @And("the returned recipe has the saved id, name {string} and description {string}")
    public void the_returned_recipe_has_saved_details(String name, String description) {
        this.returnedRecipe = this.responseSpec
                .expectBody(Recipe.class)
                .returnResult().getResponseBody();

        assertThat(this.returnedRecipe).isNotNull();
        assertThat(this.returnedRecipe.getId()).isEqualTo(this.savedId.intValue());
        assertThat(this.returnedRecipe.getName()).isEqualTo(name);
        assertThat(this.returnedRecipe.getDescription()).isEqualTo(description);
    }

    @And("the response body is empty")
    public void the_response_body_is_empty() {
        this.responseSpec.expectBody().isEmpty();
    }

    @Given("a saved recipe review with name {string}, description {string}, summary {string}, score {int} and improvements {string}")
    public void a_saved_recipe_review(String name, String description, String summary, int score, String improvements) {
        RecipeReview review = new RecipeReview(name, description);
        review.setReviewSummary(summary);
        review.setScoreOutOfTen(score);
        review.setImprovements(improvements);
        RecipeReview savedReview = recipeReviewRepository.save(review);
        assertThat(savedReview.getId()).isPositive();
        this.savedId = savedReview.getId();
    }

    @And("the returned review has the saved id, name {string}, description {string}, summary {string}, score {int} and improvements {string}")
    public void the_returned_review_has_saved_details(String name, String description, String summary, int score, String improvements) {
        this.returnedReview = this.responseSpec
                .expectBody(RecipeReview.class)
                .returnResult().getResponseBody();

        assertThat(this.returnedReview).isNotNull();
        assertThat(this.returnedReview.getId()).isEqualTo(this.savedId.intValue());
        assertThat(this.returnedReview.getRecipeName()).isEqualTo(name);
        assertThat(this.returnedReview.getRecipeDescription()).isEqualTo(description);
        assertThat(this.returnedReview.getReviewSummary()).isEqualTo(summary);
        assertThat(this.returnedReview.getScoreOutOfTen()).isEqualTo(score);
        assertThat(this.returnedReview.getImprovements()).isEqualTo(improvements);
    }
}
