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