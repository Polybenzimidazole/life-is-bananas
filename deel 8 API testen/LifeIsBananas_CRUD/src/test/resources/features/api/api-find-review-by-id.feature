Feature: Een specifieke AI-receptreview ophalen via de REST-API

  Background:
    Given a request url "/ai/recipes/analyze"
    And a request json payload
      """
      {
        "recipeName": "Bananensmoothie",
        "recipeDescription": "Smoothie van banaan, yoghurt en honing"
      }
      """
    When the request sends POST

  Scenario: Een bestaande review ophalen op ID
    Given a request url "/ai/recipes/1"
    When the request sends GET
    Then the response status is "200 OK"
    And the response json contains the details of a RecipeReview object

  Scenario: Een onbestaande review opvragen geeft 404
    Given a request url "/ai/recipes/9999"
    When the request sends GET
    Then the response status is "404 Not Found"