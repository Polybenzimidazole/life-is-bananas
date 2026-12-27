Feature: Een specifiek recept ophalen via de REST-API

  Background:
    Given a request url "/recipes/add"
    And a request json payload
      """
      {
        "name": "Bananenmuffins",
        "description": "Luchtige muffins met rijpe bananen"
      }
      """
    When the request sends POST

  Scenario: Eén specifiek recept ophalen via GET
    Given a request url "/recipes/1"
    When the request sends GET
    Then the response status is "200 OK"
    And the response json contains the details of a Recipe object