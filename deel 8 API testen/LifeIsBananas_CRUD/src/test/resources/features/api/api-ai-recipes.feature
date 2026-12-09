Feature: AI Receptbeoordelingen via de REST-API

  Scenario: Een receptanalyse uitvoeren via AI POST
    Given a request url "/ai/recipes/analyze"
    And a request json payload
      """
      {
        "recipeName": "Bananenbrood Special",
        "recipeDescription": "Heerlijk bananenbrood met chocoladestukjes en walnoten"
      }
      """
    When the request sends POST
    Then the response status is "200 OK"
    And the returned review has recipe name "Bananenbrood Special"

  Scenario: Alle AI-analyses ophalen via GET
    Given a request url "/ai/recipes/all"
    When the request sends GET
    Then the response status is "200 OK"
    And the response json contains a list of recipe reviews

  Scenario: Een specifieke AI-analyse ophalen via GET
    Given a saved recipe review with name "Bananensmoothie", description "Banaan met melk", summary "Een eenvoudige smoothie", score 8 and improvements "Gebruik minder suiker"
    And a request url "/ai/recipes/" with the saved id
    When the request sends GET
    Then the response status is "200 OK"
    And the returned review has the saved id, name "Bananensmoothie", description "Banaan met melk", summary "Een eenvoudige smoothie", score 8 and improvements "Gebruik minder suiker"

  Scenario: Een niet-bestaande AI-analyse ophalen via GET
    Given a request url "/ai/recipes/2147483647"
    When the request sends GET
    Then the response status is "200 OK"
    And the response body is empty
