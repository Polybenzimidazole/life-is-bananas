package org.example.service;

import org.example.domain.RecipeReview;
import java.util.List;

public interface RecipeReviewService {

    RecipeReview analyzeAndSaveReview(RecipeReview reviewInput);

    RecipeReview getReview(int id);

    List<RecipeReview> getAllReviews();
}