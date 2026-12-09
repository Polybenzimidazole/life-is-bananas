# language: nl
@review
Functionaliteit: Receptbeoordelingen opzoeken

  Scenario: Een bestaande beoordeling opzoeken
    Gegeven de volgende beoordelingen bestaan
      | naam         | beschrijving     | samenvatting | score | verbeteringen |
      | Banana Bread | Cake met bananen | Goed recept  | 8     | Meer fruit    |
    Als ik de beoordeling van "Banana Bread" opzoek
    Dan krijg ik een beoordeling voor "Banana Bread" met beschrijving "Cake met bananen"
    En bevat de beoordeling samenvatting "Goed recept", score 8 en verbeteringen "Meer fruit"

  Scenario: Een niet-bestaande beoordeling opzoeken
    Gegeven er bestaat geen beoordeling met id -1
    Als ik een beoordeling met id -1 opzoek
    Dan krijg ik geen beoordeling terug
