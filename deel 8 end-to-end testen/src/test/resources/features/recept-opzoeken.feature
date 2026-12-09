# language: nl
Functionaliteit: Een recept opzoeken op id via de browser
  Als bio-ingenieur wil ik een recept opzoeken met zijn id,
  zodat ik snel de beschrijving van dat ene recept zie.

  Achtergrond:
    Gegeven de receptenservice bevat de volgende recepten
      | naam            | beschrijving     |
      | Banana Bread    | Cake met bananen |
      | Bananensmoothie | Met melk         |
    En ik heb de receptenpagina geopend

  Scenario: Een bestaand recept opzoeken
    Als ik het recept "Banana Bread" opzoek op zijn id
    Dan toont de zoekfunctie "Gevonden: Banana Bread - Cake met bananen"

  Scenario: Een id opzoeken dat niet bestaat
    Gegeven er bestaat geen recept met id 999999
    Als ik het recept met id "999999" opzoek
    Dan toont de zoekfunctie "Recept niet gevonden!"

  Abstract Scenario: Een ongeldig id wordt niet opgezocht
    Als ik het recept met id "<id>" opzoek
    Dan toont de zoekfunctie "Voer een geldig ID in."

    Voorbeelden:
      | id     |
      | banaan |
      | -1     |
      | 1.5    |
