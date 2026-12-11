# Deel 8: end-to-end-testen met Selenium, Cucumber en Java

Deze testen controleren de volledige keten van deel 7 zoals een gebruiker ze
ziet. Een echte Chrome klikt door de Vue-pagina, de Node.js/Express-server stuurt
de verzoeken door naar de receptenmicroservice of de AI-microservice. Beide
microservices hebben een eigen databank.

```
Cucumber-scenario (Java)
  └─ Selenium ─► Chrome ─► Express-frontend :5000 ─► /api ─► receptenmicroservice :8085 ─► databank
                                                                    ▲
  testgegevens klaarzetten en nakijken via de REST-API ─────────────┘
  Express-frontend :5000 ─► /api/ai/recipes ─► AI-microservice :8086 ─► OpenAI + eigen databank
```

De [servicetesten](../deel%208%20servicetesten) roepen de servicelaag aan in
hetzelfde proces. Deze testen gaan via de browser over HTTP, door alle lagen
heen.

## Wat je nodig hebt

| | |
|---|---|
| Java | 21 of hoger |
| Maven | de Maven die in IntelliJ zit volstaat |
| Node.js | 18 of hoger (voor de frontend) |
| Chrome | Selenium Manager haalt zelf de passende chromedriver op |

## 1. De microservices starten (deel 7)

```powershell
cd "deel 7 microservice CRUD/LifeIsBananas_CRUD"
mvn spring-boot:run "-Dspring-boot.run.profiles=h2"
```

Het profiel `h2` draait op een databank in het geheugen, zonder MySQL. Zonder
profiel gebruikt de service MySQL zoals in `application.yml`.

Voor de optionele live AI-test start je ook de afzonderlijke AI-microservice
in een tweede terminal vanuit de hoofdmap van de repository:

```powershell
cd "deel 7 microservice AI/LifeIsBananas_AI"
mvn spring-boot:run "-Dspring-boot.run.profiles=h2"
```

In IntelliJ kun je hiervoor **Deel 7 - Microservice (H2)** en
**Deel 7 - AI Microservice (H2)** gebruiken. Voor de standaard CRUD-testen
hoeft de AI-microservice niet te draaien.

> De testen verwijderen **alle recepten** in de service waar ze naar wijzen, en
> zetten per scenario hun eigen recepten klaar. Gebruik dus geen service met
> gegevens die je wilt houden.

## 2. De frontend starten (deel 7)

```powershell
cd "deel 7 frontend/deel 7 front-end/src/main"
npm install
npm start
```

De pagina staat op <http://localhost:5000>. Met omgevingsvariabelen kies je een
andere poort (`PORT`) of een andere microservice (`RECIPES_API_URL`, standaard
`http://localhost:8085`) of AI-microservice (`AI_API_URL`, standaard
`http://localhost:8086`).

## 3. De testen draaien

```powershell
cd "deel 8 end-to-end testen"
mvn verify
```

Of in IntelliJ: klik rechts op deze `pom.xml` › **Add as Maven Project**, en
start daarna **Deel 8 - End-to-end testen** of de klasse `EndToEndTestSuite`.

Voor de eerste test controleert de suite of de service en de frontend
antwoorden. Is er één niet gestart, dan stopt de suite meteen met een melding
die zegt wat je moet starten. Bij een `@live`-scenario wordt ook de
AI-microservice rechtstreeks en via de frontend gecontroleerd.

Het rapport staat in `target/cucumber-reports/end-to-end.html`. Bij een mislukt
scenario hangt er een schermafbeelding van de browser aan.

### Instellingen

Op de Maven-commandolijn met `-D...`, of als VM-optie in een IntelliJ
JUnit-configuratie:

| Eigenschap | Standaard | Betekenis |
|---|---|---|
| `e2e.frontend.url` | `http://localhost:5000` | waar de frontend draait |
| `e2e.api.url` | `http://localhost:8085` | dezelfde microservice waar de frontend naar doorstuurt |
| `e2e.ai.api.url` | `http://localhost:8086` | AI-microservice voor de live-test |
| `e2e.headless` | `false` | `true` laat Chrome onzichtbaar draaien |
| `e2e.wachttijd` | `10` | seconden wachten op de pagina |
| `e2e.ai.wachttijd` | `90` | seconden wachten op een AI-beoordeling |
| `cucumber.filter.tags` | `not @live` | welke scenario's draaien |

```powershell
mvn verify "-De2e.headless=true"
```

### De AI-beoordeling (`@live`)

[recept-beoordelen.feature](src/test/resources/features/recept-beoordelen.feature)
laat de AI-microservice echt OpenAI aanroepen. Daarvoor moet de AI-microservice
gestart zijn met een geldige `SPRING_AI_OPENAI_API_KEY`. Daarom staat dit scenario
standaard uit. De CRUD-service- en API-testen hebben geen OpenAI-sleutel nodig:

```powershell
mvn verify "-Dcucumber.filter.tags=@live"                # enkel de AI-test
mvn verify "-Dcucumber.filter.tags=@live or not @live"   # alles
```

Zonder sleutel toont de pagina "De AI-beoordeling is mislukt" en faalt het
scenario op die melding.

## De scenario's

| Feature | Wat de gebruiker doet |
|---|---|
| [recepten-bekijken](src/test/resources/features/recepten-bekijken.feature) | de lijst zien, een lege lijst, opnieuw ophalen na een wijziging elders |
| [recept-toevoegen](src/test/resources/features/recept-toevoegen.feature) | een recept toevoegen, een recept zonder naam wordt geweigerd |
| [recept-opzoeken](src/test/resources/features/recept-opzoeken.feature) | zoeken op id: gevonden, onbekend, ongeldig (`Abstract Scenario`) |
| [recept-wijzigen](src/test/resources/features/recept-wijzigen.feature) | wijzigen, annuleren, wijzigen zonder naam wordt geweigerd |
| [recept-verwijderen](src/test/resources/features/recept-verwijderen.feature) | één recept verwijderen, alles verwijderen met en zonder bevestiging |
| [recept-beoordelen](src/test/resources/features/recept-beoordelen.feature) | een AI-beoordeling vragen (`@live`) |

Elke "Dan" kijkt naar wat de gebruiker op de pagina ziet. Na toevoegen, wijzigen
en verwijderen controleert het scenario ook in de microservice zelf of de
wijziging echt bewaard is. Een pagina die het juiste toont maar niets opslaat,
valt zo ook op.

## Hoe het in elkaar zit

```
src/test/java/org/example/e2e/
├── EndToEndTestSuite.java        draait alle features (JUnit Platform Suite)
├── steps/
│   └── ReceptenStepDefinitions   Gegeven / Als / Dan, zonder HTML-details
├── pageobjects/
│   ├── ReceptenPagina            toegang tot de pagina
│   ├── ReceptenLijst             lijst, wijzigen, verwijderen en AI
│   ├── ToevoegFormulier          recept toevoegen
│   ├── ZoekFormulier             recept zoeken
│   └── PaginaHandelingen         gedeelde Selenium-hulpmethodes
└── support/
    ├── ReceptenService           REST-client voor de microservice (testgegevens)
    ├── Browser                   start en sluit Chrome, schermafbeelding bij fouten
    ├── Browserwacht              wachten dat tegen het hertekenen van Vue kan
    ├── Omgevingscontrole         draait alles voor de eerste test?
    ├── Testomgeving              adressen en instellingen
    └── Recept                    naam + beschrijving
src/test/resources/
├── features/                     de scenario's, in het Nederlands (# language: nl)
└── junit-platform.properties     zet @live standaard uit
```

De lagen zijn dezelfde als in Project 4: de stappen spreken over recepten, het
page objects over knoppen en velden. Krijgt de pagina een andere opmaak, dan
veranderen alleen de betrokken page objects.

## Keuzes die uitleg verdienen

- **De testgegevens gaan via de REST-API, niet via de databank.** Zo werken de
  testen even goed tegen MySQL als tegen H2, en hoeven ze het databankschema
  niet te kennen. Elk scenario begint met een "Gegeven" die alle recepten
  verwijdert en een vaste set terugzet.
- **Geen vaste pauzes.** Elke actie op de pagina verhoogt het getal
  `data-afgehandeld` op `#receptenbeheer`. Het page object leest dat getal voor
  de klik en wacht tot het gestegen is. Dan is het antwoord van de service
  binnen en heeft Vue de pagina bijgewerkt, hoe snel of traag dat ook gaat.
- **Velden leegmaken met het toetsenbord.** `WebElement.clear()` maakt het veld
  wel leeg, maar zonder het `input`-event waar Vue's `v-model` op wacht. Vue zou
  dan de oude waarde bewaren.
- **De frontend stuurt `/api` door naar de microservice.** De browser praat
  alleen met de Express-server, dus er zijn geen CORS-problemen, ook niet
  vanaf `127.0.0.1`. Express stuurt CRUD-verzoeken naar 8085 en AI-verzoeken
  naar 8086.
- **Vue komt uit `node_modules`, niet van een CDN.** De pagina werkt zo ook
  zonder internet en de testen draaien altijd tegen dezelfde Vue-versie.

## Wat er in deel 7 aangepast is

De frontend werkte niet en is hersteld. Deze fouten zijn opgelost:

- `fetchAllRecipes` gebruikte een niet-bestaande variabele `data`: de lijst
  verscheen nooit.
- De AI-knop stond buiten de `v-for` en verwees naar `recipe`. Vue liep daarop
  vast en toonde een lege pagina.
- `aiApiUrl` bestond niet; het endpoint is `/ai/recipes/analyze`. Het veld
  `bioEngineerAdvice` bestaat niet in `RecipeReview` en wordt niet meer getoond.
- `express.static('public')` hing af van de map waaruit je startte.

Nieuw in de frontend: een recept wijzigen en verwijderen, foutmeldingen op de
pagina in plaats van `alert()`, en een controle op een lege naam en een
ongeldig id. **"Verwijder alles"** verwijderde vroeger enkel de lijst op het
scherm. Nu verwijdert het na bevestiging alle recepten in de microservice,
zoals het commentaar in de oude code al voorzag. De backend is daarna opgesplitst
in twee afzonderlijke Spring Boot-microservices met elk een H2-profiel.
