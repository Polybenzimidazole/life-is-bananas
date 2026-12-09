package org.example.steps;

import io.cucumber.datatable.DataTable;
import io.cucumber.java.Before;
import io.cucumber.java.nl.Als;
import io.cucumber.java.nl.Dan;
import io.cucumber.java.nl.Gegeven;
import org.example.dao.RecipeRepository;
import org.example.domain.Recipe;
import org.example.service.RecipeService;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.assertj.core.api.Assertions.tuple;

public class RecipeServiceStepDefinitions {

    @Autowired
    private RecipeService recipeService;

    @Autowired
    private RecipeRepository recipeRepository;

    private final Map<String, Integer> recipeIds = new HashMap<>();
    private Recipe lastRecipe;
    private List<Recipe> lastRecipes;
    private Throwable lastError;
    private int lastId;

    @Before("@crud")
    public void resetTestData() {
        recipeRepository.deleteAll();
        recipeIds.clear();
        lastRecipe = null;
        lastRecipes = null;
        lastError = null;
        lastId = 0;
    }

    @Gegeven("er zijn geen recepten")
    public void erZijnGeenRecepten() {
        assertThat(recipeRepository.count()).isZero();
    }

    @Gegeven("de volgende recepten bestaan")
    public void deVolgendeReceptenBestaan(DataTable dataTable) {
        for (Map<String, String> row : dataTable.asMaps()) {
            Recipe recipe = recipeRepository.save(new Recipe(
                    row.get("naam"), row.get("beschrijving")));
            recipeIds.put(recipe.getName(), recipe.getId());
        }
        assertThat(recipeRepository.count()).isEqualTo(recipeIds.size());
    }

    @Gegeven("er bestaat geen recept met id {int}")
    public void erBestaatGeenReceptMetId(int id) {
        assertThat(recipeRepository.existsById(id)).isFalse();
    }

    @Als("ik een recept toevoeg met naam {string} en beschrijving {string}")
    public void ikVoegEenReceptToe(String name, String description) {
        lastRecipe = recipeService.addRecipe(new Recipe(name, description));
        assertThat(lastRecipe).isNotNull();
        lastId = lastRecipe.getId();
    }

    @Als("ik het recept {string} opzoek")
    public void ikZoekEenReceptOp(String name) {
        lastId = idVan(name);
        lastRecipe = recipeService.getRecipe(lastId);
    }

    @Als("ik een recept met id {int} opzoek")
    public void ikZoekEenReceptOpMetId(int id) {
        lastRecipe = recipeService.getRecipe(id);
    }

    @Als("ik alle recepten opvraag")
    public void ikVraagAlleReceptenOp() {
        lastRecipes = recipeService.getAllRecipes();
    }

    @Als("ik het recept {string} wijzig naar naam {string} en beschrijving {string}")
    public void ikWijzigEenRecept(String originalName, String name, String description) {
        lastId = idVan(originalName);
        lastRecipe = recipeService.updateRecipe(lastId, new Recipe(name, description));
    }

    @Als("ik het recept met id {int} wijzig naar naam {string} en beschrijving {string}")
    public void ikWijzigEenReceptMetId(int id, String name, String description) {
        lastError = catchThrowable(() -> recipeService.updateRecipe(id, new Recipe(name, description)));
    }

    @Als("ik het recept {string} verwijder")
    public void ikVerwijderEenRecept(String name) {
        lastId = idVan(name);
        recipeService.deleteRecipe(lastId);
    }

    @Dan("is het aantal opgeslagen recepten {int}")
    public void zijnErReceptenOpgeslagen(int count) {
        assertThat(recipeRepository.count()).isEqualTo(count);
    }

    @Dan("heeft het recept een geldig id")
    public void heeftHetReceptEenGeldigId() {
        assertThat(lastId).isPositive();
    }

    @Dan("krijg ik een recept met naam {string} en beschrijving {string}")
    public void krijgIkEenRecept(String name, String description) {
        assertThat(lastRecipe).isNotNull();
        assertThat(lastRecipe.getName()).isEqualTo(name);
        assertThat(lastRecipe.getDescription()).isEqualTo(description);
        assertThat(lastRecipe.getId()).isEqualTo(lastId);
    }

    @Dan("is het recept opgeslagen met naam {string} en beschrijving {string}")
    public void isHetReceptOpgeslagen(String name, String description) {
        assertThat(lastRecipe).isNotNull();
        assertThat(lastRecipe.getId()).isEqualTo(lastId);
        assertThat(lastRecipe.getName()).isEqualTo(name);
        assertThat(lastRecipe.getDescription()).isEqualTo(description);
        Recipe storedRecipe = recipeRepository.findById(lastId).orElseThrow();
        assertThat(storedRecipe.getName()).isEqualTo(name);
        assertThat(storedRecipe.getDescription()).isEqualTo(description);
    }

    @Dan("krijg ik geen recept terug")
    public void krijgIkGeenReceptTerug() {
        assertThat(lastRecipe).isNull();
    }

    @Dan("krijg ik een lege receptenlijst")
    public void krijgIkEenLegeReceptenlijst() {
        assertThat(lastRecipes).isEmpty();
    }

    @Dan("krijg ik de volgende recepten terug")
    public void krijgIkDeVolgendeReceptenTerug(DataTable dataTable) {
        var expected = dataTable.asMaps().stream()
                .map(row -> tuple(row.get("naam"), row.get("beschrijving")))
                .toList();
        assertThat(lastRecipes)
                .extracting(Recipe::getName, Recipe::getDescription)
                .containsExactlyInAnyOrderElementsOf(expected);
    }

    @Dan("krijg ik een foutmelding voor het ontbrekende recept met id {int}")
    public void krijgIkEenFoutmelding(int id) {
        assertThat(lastError).isInstanceOf(RuntimeException.class)
                .hasMessage("Recipe niet gevonden met id: " + id);
    }

    @Dan("bestaat het verwijderde recept niet meer")
    public void bestaatHetVerwijderdeReceptNietMeer() {
        assertThat(recipeRepository.existsById(lastId)).isFalse();
    }

    @Dan("bestaat het recept {string} nog")
    public void bestaatHetReceptNog(String name) {
        assertThat(recipeRepository.existsById(idVan(name))).isTrue();
    }


    @Als("ik het recept met id {int} verwijder")
    public void ikVerwijderEenReceptMetId(int id) {
        lastId = id;
        recipeService.deleteRecipe(id);
    }

    private int idVan(String name) {
        Integer id = recipeIds.get(name);
        assertThat(id).as("Id van recept %s", name).isNotNull();
        return id;
    }
}
