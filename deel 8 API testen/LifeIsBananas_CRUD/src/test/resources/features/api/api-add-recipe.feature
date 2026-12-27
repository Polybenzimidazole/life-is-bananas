Feature: Recepten beheren via de REST-API

  Scenario: Een nieuw recept toevoegen via POST
    Given a request url "/recipes/add"
    And a request json payload
      """
      {
        "name": "Bananenpannenkoeken",
        "description": "Gezonde pannenkoeken met rijpe bananen"
      }
      """
    When the request sends POST
    Then the response status is "200 OK"
    And the returned recipe has name "Bananenpannenkoeken"

  Scenario: Alle recepten ophalen via GET
    Given a request url "/recipes/all"
    When the request sends GET
    Then the response status is "200 OK"
    And the response json contains a list of recipes

  Scenario: Eén specifiek recept ophalen via GET
    Given a request url "/recipes/1"
    When the request sends GET
    Then the response status is "200 OK"
    And the response json contains the details of a Recipe object