package org.example;

import io.restassured.module.mockmvc.RestAssuredMockMvc;
import org.example.Controllers.RecipeController;
import org.example.domain.Recipe;
import org.example.service.RecipeService;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;

import java.util.List;

@SpringBootTest
public abstract class BaseTestClass {

    @Autowired
    private RecipeController recipeController;

    @MockBean
    private RecipeService recipeService;

    @BeforeEach
    public void setup() {
        // 1. Préparation des données factices (Mocks)
        Recipe recipe1 = new Recipe();
        recipe1.setId(1);
        recipe1.setName("Spaghetti Bolognese");
        recipe1.setDescription("Klassieke Italiaanse pasta met gehakt en tomatensaus.");

        Recipe recipe2 = new Recipe();
        recipe2.setId(2);
        recipe2.setName("Bananenpannenkoeken");
        recipe2.setDescription("Luchtige pannenkoeken van rijpe bananen en eieren.");

        Recipe newRecipeCreated = new Recipe();
        newRecipeCreated.setId(3);
        newRecipeCreated.setName("Caesarsalade");
        newRecipeCreated.setDescription("Frisse salade met gegrilde kip.");

        // 2. Définition du comportement du service mocké
        Mockito.when(recipeService.getRecipe(1)).thenReturn(recipe1);
        Mockito.when(recipeService.getAllRecipes()).thenReturn(List.of(recipe1, recipe2));
        Mockito.when(recipeService.addRecipe(Mockito.any(Recipe.class))).thenReturn(newRecipeCreated);

        // 3. Initialisation de RestAssuredMockMvc avec votre contrôleur
        RestAssuredMockMvc.standaloneSetup(recipeController);
    }
}
