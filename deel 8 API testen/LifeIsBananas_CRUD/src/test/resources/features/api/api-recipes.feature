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

  Scenario: Een bestaand recept wijzigen via PUT
    Given a recipe exists with name "Bananencake" and description "Cake met bananen"
    And a request url "/recipes/update/" with the saved id
    And a request json payload
      """
      {
        "name": "Bananencake met chocolade",
        "description": "Cake met bananen en chocolade"
      }
      """
    When the request sends PUT
    Then the response status is "200 OK"
    And the returned recipe has the saved id, name "Bananencake met chocolade" and description "Cake met bananen en chocolade"
    Given a request url "/recipes/" with the saved id
    When the request sends GET
    Then the response status is "200 OK"
    And the returned recipe has the saved id, name "Bananencake met chocolade" and description "Cake met bananen en chocolade"

  Scenario: Een bestaand recept verwijderen via DELETE
    Given a recipe exists with name "Bananenmuffin" and description "Muffin met banaan"
    And a request url "/recipes/delete/" with the saved id
    When the request sends DELETE
    Then the response status is "200 OK"
    And the response body is empty
    Given a request url "/recipes/" with the saved id
    When the request sends GET
    Then the response status is "200 OK"
    And the response body is empty

  Scenario: Een niet-bestaand recept ophalen via GET
    Given a request url "/recipes/2147483647"
    When the request sends GET
    Then the response status is "200 OK"
    And the response body is empty

  Scenario: Een recept ophalen met een ongeldig ID
    Given a request url "/recipes/banaan"
    When the request sends GET
    Then the response status is "400 Bad Request"

  Scenario: Een recept toevoegen met ongeldige JSON
    Given a request url "/recipes/add"
    And a request json payload
      """
      {"name":
      """
    When the request sends POST
    Then the response status is "400 Bad Request"
