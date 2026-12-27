Feature: Een recept laten analyseren door AI via de REST-API

  Scenario: Een geldig recept laten analyseren
    Given a request url "/ai/recipes/analyze"
    And a request json payload
      """
      {
        "recipeName": "Bananenpannenkoeken",
        "recipeDescription": "Pannenkoeken van rijpe bananen, eieren en havermout"
      }
      """
    When the request sends POST
    Then the response status is "200 OK"
    And the returned review has recipe name "Bananenpannenkoeken"
    And the returned review has a valid score and summary

  Scenario: Een recept analyseren met ontbrekende gegevens
    Given a request url "/ai/recipes/analyze"
    And a request json payload
      """
      {
        "recipeName": "",
        "recipeDescription": ""
      }
      """
    When the request sends POST
    Then the response status is "400 Bad Request"