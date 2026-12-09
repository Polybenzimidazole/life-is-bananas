package org.example.e2e.pageobjects;

import org.example.e2e.support.Recept;
import org.example.e2e.support.Testomgeving;
import org.openqa.selenium.WebDriver;

import java.util.List;

public class ReceptenPagina extends PaginaHandelingen {

    private final ReceptenLijst receptenLijst;
    private final ToevoegFormulier toevoegFormulier;
    private final ZoekFormulier zoekFormulier;

    public ReceptenPagina(WebDriver driver) {
        super(driver);
        this.receptenLijst = new ReceptenLijst(driver);
        this.toevoegFormulier = new ToevoegFormulier(driver);
        this.zoekFormulier = new ZoekFormulier(driver);
    }

    /** Opent de pagina en wacht tot de receptenlijst een eerste keer geladen is. */
    public ReceptenPagina open() {
        driver.get(Testomgeving.frontendUrl() + "/");
        wacht().until(d -> afgehandeld() >= 1);
        return this;
    }

    public void haalAlleReceptenOp() {
        receptenLijst.haalAlleReceptenOp();
    }

    public void voegReceptToe(String naam, String beschrijving) {
        toevoegFormulier.voegReceptToe(naam, beschrijving);
    }

    public void zoekOpId(String id) {
        zoekFormulier.zoekOpId(id);
    }

    public void wijzigRecept(String naam, String nieuweNaam, String nieuweBeschrijving) {
        receptenLijst.wijzigRecept(naam, nieuweNaam, nieuweBeschrijving);
    }

    public void begintWijzigingEnAnnuleert(String naam, String nieuweNaam) {
        receptenLijst.begintWijzigingEnAnnuleert(naam, nieuweNaam);
    }

    public void verwijderRecept(String naam) {
        receptenLijst.verwijderRecept(naam);
    }

    public void verwijderAlleRecepten(boolean bevestigen) {
        receptenLijst.verwijderAlleRecepten(bevestigen);
    }

    public void laatBeoordelenDoorAi(String naam) {
        receptenLijst.laatBeoordelenDoorAi(naam);
    }

    public List<Recept> zichtbareRecepten() {
        return receptenLijst.zichtbareRecepten();
    }

    public String legeLijstMelding() {
        return receptenLijst.legeLijstMelding();
    }

    public String lijstMelding() {
        return receptenLijst.lijstMelding();
    }

    public String toevoegMelding() {
        return toevoegFormulier.toevoegMelding();
    }

    public Recept toevoegFormulier() {
        return toevoegFormulier.toevoegFormulier();
    }

    public String zoekresultaat() {
        return zoekFormulier.zoekresultaat();
    }

    public String wijzigMelding() {
        return receptenLijst.wijzigMelding();
    }

    public String aiFoutmelding(String naam) {
        return receptenLijst.aiFoutmelding(naam);
    }

    public AiBeoordeling aiBeoordeling(String naam) {
        return receptenLijst.aiBeoordeling(naam);
    }

    public record AiBeoordeling(int score, String samenvatting, String verbeterpunten) {
    }
}
