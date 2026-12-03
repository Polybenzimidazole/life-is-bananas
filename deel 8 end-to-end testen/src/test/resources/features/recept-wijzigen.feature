# language: nl
Functionaliteit: Een recept wijzigen via de browser
  Als bio-ingenieur wil ik de naam en beschrijving van een recept aanpassen,
  zodat de receptenservice altijd de juiste gegevens bevat.

  Achtergrond:
    Gegeven de receptenservice bevat de volgende recepten
      | naam            | beschrijving     |
      | Banana Bread    | Cake met bananen |
      | Bananensmoothie | Met melk         |
    En ik heb de receptenpagina geopend

  Scenario: Een recept wijzigen
    Als ik het recept "Banana Bread" wijzig naar naam "Banana Cake" en beschrijving "Cake met chocolade"
    Dan toont de receptenlijst de melding "Recept gewijzigd: Banana Cake"
    En zie ik de volgende recepten
      | naam            | beschrijving       |
      | Banana Cake     | Cake met chocolade |
      | Bananensmoothie | Met melk           |
    En heeft het recept "Banana Bread" in de receptenservice nu naam "Banana Cake" en beschrijving "Cake met chocolade"
    En is het aantal recepten in de receptenservice 2

  Scenario: Een wijziging annuleren
    Als ik het recept "Banana Bread" begin te wijzigen naar naam "Banana Cake" maar annuleer
    Dan zie ik de volgende recepten
      | naam            | beschrijving     |
      | Banana Bread    | Cake met bananen |
      | Bananensmoothie | Met melk         |
    En heeft het recept "Banana Bread" in de receptenservice nu naam "Banana Bread" en beschrijving "Cake met bananen"

  Scenario: Een recept kan niet zonder naam bewaard worden
    Als ik het recept "Banana Bread" wijzig naar naam "" en beschrijving "Cake met chocolade"
    Dan toont het wijzigformulier de melding "Vul een naam in."
    En heeft het recept "Banana Bread" in de receptenservice nu naam "Banana Bread" en beschrijving "Cake met bananen"
