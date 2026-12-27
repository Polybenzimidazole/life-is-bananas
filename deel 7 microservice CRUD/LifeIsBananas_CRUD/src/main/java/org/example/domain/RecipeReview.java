package org.example.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class RecipeReview {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private int id;

    private String recipeName;

    @Column(length = 1000)
    private String recipeDescription;

    @Column(length = 1000)
    private String reviewSummary;

    private int scoreOutOfTen;

    @Column(length = 1000)
    private String improvements;

    public RecipeReview() {}

    public RecipeReview(String recipeName, String recipeDescription) {
        this.recipeName = recipeName;
        this.recipeDescription = recipeDescription;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getRecipeName() { return recipeName; }
    public void setRecipeName(String recipeName) { this.recipeName = recipeName; }

    public String getRecipeDescription() { return recipeDescription; }
    public void setRecipeDescription(String recipeDescription) { this.recipeDescription = recipeDescription; }

    public String getReviewSummary() { return reviewSummary; }
    public void setReviewSummary(String reviewSummary) { this.reviewSummary = reviewSummary; }

    public int getScoreOutOfTen() { return scoreOutOfTen; }
    public void setScoreOutOfTen(int scoreOutOfTen) { this.scoreOutOfTen = scoreOutOfTen; }

    public String getImprovements() { return improvements; }
    public void setImprovements(String improvements) { this.improvements = improvements; }
}
