# language: nl
Functionaliteit: Een recept toevoegen via de browser
  Als bio-ingenieur wil ik een nieuw recept invullen in de webtoepassing,
  zodat het in de receptenservice bewaard wordt.

  Scenario: Een nieuw recept toevoegen
    Gegeven de receptenservice bevat de volgende recepten
      | naam            | beschrijving |
      | Bananensmoothie | Met melk     |
    En ik heb de receptenpagina geopend
    Als ik het recept "Banana Bread" met beschrijving "Cake met bananen" toevoeg
    Dan toont het toevoegformulier de melding "Recept toegevoegd: Banana Bread"
    En is het toevoegformulier leeggemaakt
    En zie ik de volgende recepten
      | naam            | beschrijving     |
      | Bananensmoothie | Met melk         |
      | Banana Bread    | Cake met bananen |
    En bevat de receptenservice de volgende recepten
      | naam            | beschrijving     |
      | Bananensmoothie | Met melk         |
      | Banana Bread    | Cake met bananen |

  Scenario: Een recept zonder naam wordt niet toegevoegd
    Gegeven de receptenservice bevat geen recepten
    En ik heb de receptenpagina geopend
    Als ik een recept zonder naam met beschrijving "Cake met bananen" toevoeg
    Dan toont het toevoegformulier de melding "Vul een naam in."
    En meldt de pagina dat er geen recepten zijn
    En is het aantal recepten in de receptenservice 0
