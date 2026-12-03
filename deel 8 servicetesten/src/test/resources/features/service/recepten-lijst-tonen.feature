# language: nl
@crud
Functionaliteit: Receptenlijst opvragen

  Scenario: Een lege receptenlijst opvragen
    Gegeven er zijn geen recepten
    Als ik alle recepten opvraag
    Dan krijg ik een lege receptenlijst

  Scenario: Meerdere recepten opvragen
    Gegeven de volgende recepten bestaan
      | naam                | beschrijving      |
      | Banana Bread        | Cake met bananen  |
      | Bananensmoothie     | Met melk          |
    Als ik alle recepten opvraag
    Dan krijg ik de volgende recepten terug
      | naam                | beschrijving      |
      | Banana Bread        | Cake met bananen  |
      | Bananensmoothie     | Met melk          |
