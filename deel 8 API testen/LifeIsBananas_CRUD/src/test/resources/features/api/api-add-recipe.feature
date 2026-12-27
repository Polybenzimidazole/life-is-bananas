Feature: Een recept toevoegen via de REST-API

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

  Scenario: Een tweede recept toevoegen naast bestaande recepten
    Given a request url "/recipes/add"
    And a request json payload
      """
      {
        "name": "Bananenbrood",
        "description": "Smeuïg bananenbrood met walnoten en kaneel"
      }
      """
    When the request sends POST
    Then the response status is "200 OK"
    And the returned recipe has name "Bananenbrood"