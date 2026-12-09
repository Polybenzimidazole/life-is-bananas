package org.example.Controllers;

import org.example.domain.RecipeReview;
import org.example.service.RecipeReviewService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/ai/recipes")
public class RecipeReviewController {

    @Autowired
    private RecipeReviewService recipeReviewService;

    @PostMapping("/analyze")
    public RecipeReview analyzeRecipe(@RequestBody RecipeReview recipeReview) {
        return recipeReviewService.analyzeAndSaveReview(recipeReview);
    }

    @GetMapping("/{id}")
    public RecipeReview getReview(@PathVariable("id") int id) {
        return recipeReviewService.getReview(id);
    }

    @GetMapping("/all")
    public List<RecipeReview> getAllReviews() {
        return recipeReviewService.getAllReviews();
    }
}