package org.example.Controllers;

import org.example.domain.RecipeReview;
import org.example.service.RecipeReviewService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/ai/recipes")
public class RecipeReviewController {

    @Autowired
    private RecipeReviewService recipeReviewService;

    @PostMapping("/analyze")
    public ResponseEntity<RecipeReview> analyzeRecipe(@RequestBody RecipeReview recipeReview) {
        if (recipeReview == null
                || recipeReview.getRecipeName() == null || recipeReview.getRecipeName().isBlank()
                || recipeReview.getRecipeDescription() == null || recipeReview.getRecipeDescription().isBlank()) {
            return ResponseEntity.badRequest().build();
        }
        return ResponseEntity.ok(recipeReviewService.analyzeAndSaveReview(recipeReview));
    }

    @GetMapping("/{id}")
    public ResponseEntity<RecipeReview> getReview(@PathVariable int id) {
        RecipeReview review = recipeReviewService.getReview(id);
        if (review == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(review);
    }

    @GetMapping("/all")
    public List<RecipeReview> getAllReviews() {
        return recipeReviewService.getAllReviews();
    }
}