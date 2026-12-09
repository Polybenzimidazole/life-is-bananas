package org.example.e2e.pageobjects;

import org.example.e2e.support.Browserwacht;
import org.example.e2e.support.Recept;
import org.example.e2e.support.Testomgeving;
import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

/**
 * De Vue-pagina "Recepten Beheer" van de frontend uit deel 7.
 * <p>
 * Alle HTML-locators en alle browsertechniek staan hier; de stapdefinities
 * spreken enkel in termen van recepten. Er staan hier geen assertions.
 * <p>
 * Elke actie die de receptenservice aanspreekt, verhoogt op de pagina het
 * getal {@code data-afgehandeld}. Na een klik wacht deze klasse tot dat getal
 * gestegen is: dan is het antwoord van de service binnen en heeft Vue de
 * pagina bijgewerkt. Zo is er geen enkele vaste pauze nodig.
 */
public class ReceptenPagina {

    private static final By BEHEER = By.id("receptenbeheer");
    private static final By RECEPTEN = By.cssSelector("#recepten-lijst li.recipe-item");
    private static final By NAAM = By.className("recipe-name");
    private static final By BESCHRIJVING = By.className("recipe-description");
    private static final By WIJZIGFORMULIER = By.cssSelector("#recepten-lijst form.bewerk-formulier");

    private final WebDriver driver;

    public ReceptenPagina(WebDriver driver) {
        this.driver = driver;
    }

    // ===== Acties =====

    /** Opent de pagina en wacht tot de receptenlijst een eerste keer geladen is. */
    public ReceptenPagina open() {
        driver.get(Testomgeving.frontendUrl() + "/");
        wacht().until(d -> afgehandeld() >= 1);
        return this;
    }

    public void haalAlleReceptenOp() {
        voerUit(() -> klik(By.id("get-recipes")));
    }

    public void voegReceptToe(String naam, String beschrijving) {
        typ(veld(By.id("name")), naam);
        typ(veld(By.id("description")), beschrijving);
        voerUit(() -> klik(By.id("add-recipe")));
    }

    public void zoekOpId(String id) {
        typ(veld(By.id("search_id")), id);
        voerUit(() -> klik(By.id("search-recipe")));
    }

    public void wijzigRecept(String naam, String nieuweNaam, String nieuweBeschrijving) {
        WebElement formulier = openWijzigformulier(naam);
        typ(formulier.findElement(By.className("edit-name")), nieuweNaam);
        typ(formulier.findElement(By.className("edit-description")), nieuweBeschrijving);
        voerUit(() -> formulier.findElement(By.className("save-btn")).click());
    }

    public void begintWijzigingEnAnnuleert(String naam, String nieuweNaam) {
        WebElement formulier = openWijzigformulier(naam);
        typ(formulier.findElement(By.className("edit-name")), nieuweNaam);
        formulier.findElement(By.className("cancel-btn")).click();
        wacht().until(ExpectedConditions.invisibilityOfElementLocated(WIJZIGFORMULIER));
    }

    public void verwijderRecept(String naam) {
        WebElement knop = recept(naam).findElement(By.className("delete-btn"));
        voerUit(knop::click);
    }

    /** "Verwijder alles" vraagt eerst een bevestiging in een dialoogvenster. */
    public void verwijderAlleRecepten(boolean bevestigen) {
        voerUit(() -> {
            klik(By.id("delete-recipes"));
            Alert venster = wacht().until(ExpectedConditions.alertIsPresent());
            if (bevestigen) {
                venster.accept();
            } else {
                venster.dismiss();
            }
        });
    }

    public void laatBeoordelenDoorAi(String naam) {
        WebElement knop = recept(naam).findElement(By.className("ai-btn"));
        voerUit(knop::click, Testomgeving.aiWachttijd());
    }

    // ===== Wat de gebruiker ziet =====

    public List<Recept> zichtbareRecepten() {
        return wacht().until(d -> d.findElements(RECEPTEN).stream()
                .map(item -> new Recept(item.findElement(NAAM).getText(), item.findElement(BESCHRIJVING).getText()))
                .toList());
    }

    public String legeLijstMelding() {
        return tekstIndienZichtbaar(By.id("lege-lijst"));
    }

    public String lijstMelding() {
        return tekstIndienZichtbaar(By.id("lijst-melding"));
    }

    public String toevoegMelding() {
        return tekst(By.id("resultaat_toevoeging"));
    }

    /** Wat er nog in de velden van het toevoegformulier staat. */
    public Recept toevoegFormulier() {
        return new Recept(waarde(By.id("name")), waarde(By.id("description")));
    }

    public String zoekresultaat() {
        return tekst(By.id("zoek_resultaat"));
    }

    public String wijzigMelding() {
        return tekst(By.cssSelector("#recepten-lijst .edit-fout"));
    }

    public String aiFoutmelding(String naam) {
        return recept(naam).findElements(By.className("ai-fout")).stream()
                .map(WebElement::getText).findFirst().orElse("");
    }

    public AiBeoordeling aiBeoordeling(String naam) {
        WebElement vak = recept(naam).findElement(By.className("ai-review-box"));
        return new AiBeoordeling(
                Integer.parseInt(vak.findElement(By.className("ai-score")).getText().trim()),
                vak.findElement(By.className("ai-summary")).getText(),
                vak.findElement(By.className("ai-improvements")).getText());
    }

    public record AiBeoordeling(int score, String samenvatting, String verbeterpunten) {
    }

    // ===== Browsertechniek =====

    private WebElement recept(String naam) {
        try {
            return wacht().until(d -> d.findElements(RECEPTEN).stream()
                    .filter(item -> item.findElements(NAAM).stream().anyMatch(n -> n.getText().equals(naam)))
                    .findFirst()
                    .orElse(null));
        } catch (TimeoutException e) {
            throw new AssertionError("Het recept '" + naam + "' staat niet in de lijst op de pagina."
                    + " Wel zichtbaar: " + zichtbareRecepten(), e);
        }
    }

    private WebElement openWijzigformulier(String naam) {
        recept(naam).findElement(By.className("edit-btn")).click();
        return wacht().until(ExpectedConditions.visibilityOfElementLocated(WIJZIGFORMULIER));
    }

    /**
     * Voert een actie uit en wacht tot de pagina meldt dat ze afgehandeld is.
     * De teller wordt vóór de klik gelezen, zodat een snel antwoord niet
     * gemist kan worden.
     */
    private void voerUit(Runnable actie) {
        voerUit(actie, Testomgeving.wachttijd());
    }

    private void voerUit(Runnable actie, Duration wachttijd) {
        int voor = afgehandeld();
        actie.run();
        new Browserwacht(driver, wachttijd).until(d -> afgehandeld() > voor);
    }

    /** Voor Vue de pagina gemount heeft, bestaat het attribuut nog niet. */
    private int afgehandeld() {
        String waarde = driver.findElement(BEHEER).getDomAttribute("data-afgehandeld");
        return waarde == null ? 0 : Integer.parseInt(waarde);
    }

    private void klik(By locator) {
        wacht().until(ExpectedConditions.elementToBeClickable(locator)).click();
    }

    private WebElement veld(By locator) {
        return wacht().until(ExpectedConditions.elementToBeClickable(locator));
    }

    /**
     * Maakt het veld leeg met het toetsenbord en typt daarna de tekst.
     * {@link WebElement#clear()} zou het veld wel leegmaken, maar zonder het
     * input-event waar v-model op wacht: Vue zou dan de oude waarde houden.
     */
    private static void typ(WebElement veld, String tekst) {
        String huidig = veld.getDomProperty("value");
        if (huidig != null && !huidig.isEmpty()) {
            veld.sendKeys(Keys.END);
            veld.sendKeys(Keys.BACK_SPACE.toString().repeat(huidig.length()));
        }
        if (!tekst.isEmpty()) {
            veld.sendKeys(tekst);
        }
    }

    private String tekst(By locator) {
        return wacht().until(ExpectedConditions.presenceOfElementLocated(locator)).getText();
    }

    private String waarde(By locator) {
        String waarde = wacht().until(ExpectedConditions.presenceOfElementLocated(locator)).getDomProperty("value");
        return waarde == null ? "" : waarde;
    }

    private String tekstIndienZichtbaar(By locator) {
        return driver.findElements(locator).stream().map(WebElement::getText).findFirst().orElse("");
    }

    private WebDriverWait wacht() {
        return new Browserwacht(driver, Testomgeving.wachttijd());
    }
}
