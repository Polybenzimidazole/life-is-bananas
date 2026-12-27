Feature: Alle AI-receptreviews ophalen via de REST-API

  Scenario: Alle bestaande reviews ophalen
    Given a request url "/ai/recipes/all"
    When the request sends GET
    Then the response status is "200 OK"
    And the response json contains a list of recipe reviews