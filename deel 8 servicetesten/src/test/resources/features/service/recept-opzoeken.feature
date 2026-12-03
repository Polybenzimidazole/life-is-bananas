# language: nl
@crud
Functionaliteit: Recepten opzoeken

  Scenario: Een bestaand recept opzoeken
    Gegeven de volgende recepten bestaan
      | naam                | beschrijving      |
      | Banana Bread        | Cake met bananen  |
      | Bananensmoothie     | Met melk          |
    Als ik het recept "Banana Bread" opzoek
    Dan krijg ik een recept met naam "Banana Bread" en beschrijving "Cake met bananen"

  Scenario: Een niet-bestaand recept opzoeken
    Gegeven er bestaat geen recept met id -1
    Als ik een recept met id -1 opzoek
    Dan krijg ik geen recept terug
