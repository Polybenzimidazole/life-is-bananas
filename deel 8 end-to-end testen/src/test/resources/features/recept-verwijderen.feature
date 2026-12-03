# language: nl
Functionaliteit: Recepten verwijderen via de browser
  Als bio-ingenieur wil ik recepten die niet meer gebruikt worden verwijderen,
  zodat de receptenlijst overzichtelijk blijft.

  Achtergrond:
    Gegeven de receptenservice bevat de volgende recepten
      | naam            | beschrijving     |
      | Banana Bread    | Cake met bananen |
      | Bananensmoothie | Met melk         |
    En ik heb de receptenpagina geopend

  Scenario: Eén recept verwijderen
    Als ik het recept "Banana Bread" verwijder
    Dan toont de receptenlijst de melding "Recept verwijderd: Banana Bread"
    En zie ik de volgende recepten
      | naam            | beschrijving |
      | Bananensmoothie | Met melk     |
    En bestaat het recept "Banana Bread" niet meer in de receptenservice
    En is het aantal recepten in de receptenservice 1

  Scenario: Alle recepten verwijderen na bevestiging
    Als ik alle recepten verwijder en dit bevestig
    Dan toont de receptenlijst de melding "Alle recepten zijn verwijderd."
    En meldt de pagina dat er geen recepten zijn
    En is het aantal recepten in de receptenservice 0

  Scenario: Zonder bevestiging wordt niets verwijderd
    Als ik alle recepten wil verwijderen maar dit niet bevestig
    Dan zie ik de volgende recepten
      | naam            | beschrijving     |
      | Banana Bread    | Cake met bananen |
      | Bananensmoothie | Met melk         |
    En is het aantal recepten in de receptenservice 2
