package org.example.e2e.pageobjects;

import org.example.e2e.pageobjects.ReceptenPagina.AiBeoordeling;
import org.example.e2e.support.Recept;
import org.example.e2e.support.Testomgeving;
import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.List;

public class ReceptenLijst extends PaginaHandelingen {

    private static final By RECEPTEN = By.cssSelector("#recepten-lijst li.recipe-item");
    private static final By NAAM = By.className("recipe-name");
    private static final By BESCHRIJVING = By.className("recipe-description");
    private static final By WIJZIGFORMULIER = By.cssSelector("#recepten-lijst form.bewerk-formulier");

    public ReceptenLijst(WebDriver driver) {
        super(driver);
    }

    public void haalAlleReceptenOp() {
        voerUit(() -> klik(By.id("get-recipes")));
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
}
