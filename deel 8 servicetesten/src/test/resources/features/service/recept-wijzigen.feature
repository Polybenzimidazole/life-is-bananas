# language: nl
@crud
Functionaliteit: Recepten wijzigen

  Scenario: Een bestaand recept wijzigen
    Gegeven de volgende recepten bestaan
      | naam         | beschrijving      |
      | Banana Bread | Cake met bananen  |
    Als ik het recept "Banana Bread" wijzig naar naam "Banana Cake" en beschrijving "Cake met chocolade"
    Dan is het recept opgeslagen met naam "Banana Cake" en beschrijving "Cake met chocolade"
    En is het aantal opgeslagen recepten 1

  Scenario: Een niet-bestaand recept wijzigen
    Gegeven er bestaat geen recept met id -1
    Als ik het recept met id -1 wijzig naar naam "Banana Cake" en beschrijving "Cake met chocolade"
    Dan krijg ik een foutmelding voor het ontbrekende recept met id -1
    En is het aantal opgeslagen recepten 0
