# language: nl
Functionaliteit: Recepten bekijken in de browser
  Als bio-ingenieur wil ik alle recepten uit de receptenservice in de webtoepassing zien,
  zodat ik weet met welke recepten ik kan werken.

  Scenario: De pagina toont alle recepten uit de receptenservice
    Gegeven de receptenservice bevat de volgende recepten
      | naam            | beschrijving     |
      | Banana Bread    | Cake met bananen |
      | Bananensmoothie | Met melk         |
    Als ik de receptenpagina open
    Dan zie ik de volgende recepten
      | naam            | beschrijving     |
      | Banana Bread    | Cake met bananen |
      | Bananensmoothie | Met melk         |

  Scenario: De pagina meldt dat er geen recepten zijn
    Gegeven de receptenservice bevat geen recepten
    Als ik de receptenpagina open
    Dan meldt de pagina dat er geen recepten zijn

  Scenario: Opnieuw ophalen toont recepten die intussen bijkwamen
    Gegeven de receptenservice bevat de volgende recepten
      | naam         | beschrijving     |
      | Banana Bread | Cake met bananen |
    En ik heb de receptenpagina geopend
    Als iemand anders intussen het recept "Bananensmoothie" met beschrijving "Met melk" toevoegt
    En ik alle recepten opnieuw ophaal
    Dan zie ik de volgende recepten
      | naam            | beschrijving     |
      | Banana Bread    | Cake met bananen |
      | Bananensmoothie | Met melk         |
