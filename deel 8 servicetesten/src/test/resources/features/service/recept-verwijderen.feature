# language: nl
@crud
Functionaliteit: Recepten verwijderen

  Scenario: Het enige recept verwijderen
    Gegeven de volgende recepten bestaan
      | naam         | beschrijving      |
      | Banana Bread | Cake met bananen  |
    Als ik het recept "Banana Bread" verwijder
    Dan bestaat het verwijderde recept niet meer
    En is het aantal opgeslagen recepten 0

  Scenario: Een recept verwijderen terwijl andere recepten behouden blijven
    Gegeven de volgende recepten bestaan
      | naam                | beschrijving      |
      | Banana Bread        | Cake met bananen  |
      | Bananensmoothie     | Met melk          |
    Als ik het recept "Banana Bread" verwijder
    Dan bestaat het verwijderde recept niet meer
    En bestaat het recept "Bananensmoothie" nog
    En is het aantal opgeslagen recepten 1

  Scenario: Een niet-bestaand recept verwijderen
    Gegeven er bestaat geen recept met id -1
    Als ik het recept met id -1 verwijder
    Dan bestaat het verwijderde recept niet meer
    En is het aantal opgeslagen recepten 0
