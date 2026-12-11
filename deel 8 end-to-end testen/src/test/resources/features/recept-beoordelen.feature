# language: nl
# Roept via de AI-microservice echt OpenAI aan: de service moet gestart zijn met een
# geldige SPRING_AI_OPENAI_API_KEY. Standaard uitgeschakeld, zie junit-platform.properties.
@live
Functionaliteit: Een recept laten beoordelen door de AI via de browser
  Als bio-ingenieur wil ik een recept laten beoordelen door de AI,
  zodat ik een score en verbeterpunten krijg.

  Scenario: Een recept laten beoordelen
    Gegeven de receptenservice bevat de volgende recepten
      | naam         | beschrijving                      |
      | Banana Bread | Cake met bananen, bloem en eieren |
    En ik heb de receptenpagina geopend
    Als ik het recept "Banana Bread" laat beoordelen door de AI
    Dan toont de pagina bij "Banana Bread" een AI-beoordeling met een score tussen 1 en 10
    En bevat de AI-beoordeling van "Banana Bread" een samenvatting en verbeterpunten
