package org.example.Controllers;


import org.example.domain.Recipe;
import org.example.service.RecipeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@CrossOrigin(origins = "http://localhost:5000")
@RequestMapping("/recipes")
public class RecipeController {

    @Autowired
    private RecipeService recipeService;

    @GetMapping("/{id}")
    public Recipe getRecipe (@PathVariable("id") int id) {
        return recipeService.getRecipe(id);
    }

    @GetMapping("all")
    public List<Recipe> getAllRecipe () {
        return recipeService.getAllRecipes();
    }

    @PostMapping("add")
    public Recipe addRecipe (@RequestBody Recipe recipe) {
        return recipeService.addRecipe(recipe);
    }

    @PutMapping("update/{id}")
    public Recipe updateRecipe (@PathVariable("id") int id,  @RequestBody Recipe recipe) {
        return recipeService.updateRecipe(id, recipe);
    }

    @DeleteMapping("delete/{id}")
    public void deleteRecipe (@PathVariable("id") int id) {
        recipeService.deleteRecipe(id);
    }

}
