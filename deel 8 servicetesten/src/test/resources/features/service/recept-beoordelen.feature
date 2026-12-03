# language: nl
@review @live
Functionaliteit: Recepten beoordelen met OpenAI

  Scenario: Een recept succesvol beoordelen en opslaan
    Gegeven er zijn geen beoordelingen
    Als ik het recept "Banana Bread" met beschrijving "Cake met bananen, bloem en eieren" laat beoordelen
    Dan krijg ik een beoordeling voor "Banana Bread" met beschrijving "Cake met bananen, bloem en eieren"
    En bevat de beoordeling een samenvatting, een score tussen 1 en 10 en verbeteringen
    En is de beoordeling opgeslagen met een geldig id
    En is het aantal opgeslagen beoordelingen 1
    En kan ik de opgeslagen beoordeling via de service terugvinden

  Scenario: Een nieuwe beoordeling toevoegen aan bestaande beoordelingen
    Gegeven de volgende beoordelingen bestaan
      | naam            | beschrijving | samenvatting | score | verbeteringen |
      | Bananensmoothie | Met melk     | Goed         | 7     | Minder suiker |
    Als ik het recept "Bananenpannenkoeken" met beschrijving "Met rijpe bananen, havermout en eieren" laat beoordelen
    Dan krijg ik een beoordeling voor "Bananenpannenkoeken" met beschrijving "Met rijpe bananen, havermout en eieren"
    En bevat de beoordeling een samenvatting, een score tussen 1 en 10 en verbeteringen
    En is de beoordeling opgeslagen met een geldig id
    En is het aantal opgeslagen beoordelingen 2
    En kan ik de opgeslagen beoordeling via de service terugvinden
