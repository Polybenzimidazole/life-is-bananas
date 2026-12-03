# language: nl
@review
Functionaliteit: Receptbeoordelingen opvragen

  Scenario: Een lege lijst van beoordelingen opvragen
    Gegeven er zijn geen beoordelingen
    Als ik alle beoordelingen opvraag
    Dan krijg ik een lege beoordelingenlijst

  Scenario: Meerdere beoordelingen opvragen
    Gegeven de volgende beoordelingen bestaan
      | naam            | beschrijving     | samenvatting | score | verbeteringen |
      | Banana Bread    | Cake met bananen | Goed recept  | 8     | Meer fruit    |
      | Bananensmoothie | Met melk         | Goed         | 7     | Minder suiker |
    Als ik alle beoordelingen opvraag
    Dan krijg ik de volgende beoordelingen terug
      | naam            | beschrijving     | samenvatting | score | verbeteringen |
      | Banana Bread    | Cake met bananen | Goed recept  | 8     | Meer fruit    |
      | Bananensmoothie | Met melk         | Goed         | 7     | Minder suiker |
