Feature: Alle recepten ophalen via de REST-API

  Background:
    Given a request url "/recipes/add"
    And a request json payload
      """
      {
        "name": "Bananensmoothie",
        "description": "Smoothie met banaan, yoghurt en havermout"
      }
      """
    When the request sends POST

  Scenario: Alle recepten ophalen via GET
    Given a request url "/recipes/all"
    When the request sends GET
    Then the response status is "200 OK"
    And the response json contains a list of recipes