# language: nl
@crud
Functionaliteit: Recepten toevoegen

  Scenario: Een eerste recept toevoegen
    Gegeven er zijn geen recepten
    Als ik een recept toevoeg met naam "Banana Bread" en beschrijving "Cake met bananen"
    Dan is het aantal opgeslagen recepten 1
    En heeft het recept een geldig id
    En is het recept opgeslagen met naam "Banana Bread" en beschrijving "Cake met bananen"

  Scenario: Een recept toevoegen aan bestaande recepten
    Gegeven de volgende recepten bestaan
      | naam                 | beschrijving       |
      | Bananenpannenkoeken  | Met rijpe bananen  |
      | Bananensmoothie      | Met melk           |
    Als ik een recept toevoeg met naam "Banana Bread" en beschrijving "Cake met bananen"
    Dan is het aantal opgeslagen recepten 3
    En heeft het recept een geldig id
    En is het recept opgeslagen met naam "Banana Bread" en beschrijving "Cake met bananen"
    En bestaat het recept "Bananenpannenkoeken" nog
    En bestaat het recept "Bananensmoothie" nog
