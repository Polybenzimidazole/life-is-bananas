package org.example.e2e.steps;

import io.cucumber.datatable.DataTable;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.BeforeAll;
import io.cucumber.java.Scenario;
import io.cucumber.java.nl.Als;
import io.cucumber.java.nl.Dan;
import io.cucumber.java.nl.Gegeven;
import org.example.e2e.pageobjects.ReceptenPagina;
import org.example.e2e.pageobjects.ReceptenPagina.AiBeoordeling;
import org.example.e2e.support.Browser;
import org.example.e2e.support.Omgevingscontrole;
import org.example.e2e.support.Recept;
import org.example.e2e.support.ReceptenService;
import org.example.e2e.support.ReceptenService.ApiRecept;
import org.example.e2e.support.Testomgeving;
import org.openqa.selenium.WebDriver;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * De stappen van de end-to-end-scenario's.
 * <p>
 * "Gegeven"-stappen zetten de begintoestand rechtstreeks in de receptenservice.
 * "Als"-stappen gebeuren altijd in de browser, via {@link ReceptenPagina}.
 * "Dan"-stappen controleren wat de gebruiker ziet, en waar nodig ook wat de
 * receptenservice daarna echt bewaard heeft.
 */
public class ReceptenStepDefinitions {

    private static final ReceptenService SERVICE = new ReceptenService(Testomgeving.apiUrl());

    private WebDriver driver;
    private ReceptenPagina pagina;
    /** Het id dat de service aan elk recept uit de "Gegeven"-stappen gaf. */
    private final Map<String, Integer> ids = new HashMap<>();

    @BeforeAll
    public static void controleerDatAllesDraait() {
        Omgevingscontrole.controleer(SERVICE);
    }

    @Before(value = "@live", order = 0)
    public void controleerDatAiDraait() {
        Omgevingscontrole.controleerAi();
    }

    @Before
    public void openBrowser() {
        driver = Browser.start();
        pagina = new ReceptenPagina(driver);
    }

    @After
    public void sluitBrowser(Scenario scenario) {
        Browser.sluit(driver, scenario);
    }

    // ===== Gegeven: begintoestand in de receptenservice =====

    @Gegeven("de receptenservice bevat geen recepten")
    public void deReceptenserviceBevatGeenRecepten() {
        SERVICE.verwijderAlles();
        ids.clear();
        assertThat(SERVICE.alleRecepten()).isEmpty();
    }

    @Gegeven("de receptenservice bevat de volgende recepten")
    public void deReceptenserviceBevatDeVolgendeRecepten(DataTable tabel) {
        deReceptenserviceBevatGeenRecepten();
        for (Recept recept : recepten(tabel)) {
            ids.put(recept.naam(), SERVICE.voegToe(recept).id());
        }
    }

    @Gegeven("er bestaat geen recept met id {int}")
    public void erBestaatGeenReceptMetId(int id) {
        assertThat(SERVICE.zoek(id)).isEmpty();
    }

    @Gegeven("ik heb de receptenpagina geopend")
    @Als("ik de receptenpagina open")
    public void ikOpenDeReceptenpagina() {
        pagina.open();
    }

    // ===== Als: wat de gebruiker in de browser doet =====

    @Als("iemand anders intussen het recept {string} met beschrijving {string} toevoegt")
    public void iemandAndersVoegtEenReceptToe(String naam, String beschrijving) {
        ids.put(naam, SERVICE.voegToe(new Recept(naam, beschrijving)).id());
    }

    @Als("ik alle recepten opnieuw ophaal")
    public void ikHaalAlleReceptenOpnieuwOp() {
        pagina.haalAlleReceptenOp();
    }

    @Als("ik het recept {string} met beschrijving {string} toevoeg")
    public void ikVoegEenReceptToe(String naam, String beschrijving) {
        pagina.voegReceptToe(naam, beschrijving);
    }

    @Als("ik een recept zonder naam met beschrijving {string} toevoeg")
    public void ikVoegEenReceptZonderNaamToe(String beschrijving) {
        pagina.voegReceptToe("", beschrijving);
    }

    @Als("ik het recept {string} opzoek op zijn id")
    public void ikZoekEenReceptOpZijnIdOp(String naam) {
        pagina.zoekOpId(String.valueOf(idVan(naam)));
    }

    @Als("ik het recept met id {string} opzoek")
    public void ikZoekEenReceptMetIdOp(String id) {
        pagina.zoekOpId(id);
    }

    @Als("ik het recept {string} wijzig naar naam {string} en beschrijving {string}")
    public void ikWijzigEenRecept(String naam, String nieuweNaam, String nieuweBeschrijving) {
        pagina.wijzigRecept(naam, nieuweNaam, nieuweBeschrijving);
    }

    @Als("ik het recept {string} begin te wijzigen naar naam {string} maar annuleer")
    public void ikAnnuleerEenWijziging(String naam, String nieuweNaam) {
        pagina.begintWijzigingEnAnnuleert(naam, nieuweNaam);
    }

    @Als("ik het recept {string} verwijder")
    public void ikVerwijderEenRecept(String naam) {
        pagina.verwijderRecept(naam);
    }

    @Als("ik alle recepten verwijder en dit bevestig")
    public void ikVerwijderAlleReceptenEnBevestig() {
        pagina.verwijderAlleRecepten(true);
    }

    @Als("ik alle recepten wil verwijderen maar dit niet bevestig")
    public void ikVerwijderAlleReceptenMaarBevestigNiet() {
        pagina.verwijderAlleRecepten(false);
    }

    @Als("ik het recept {string} laat beoordelen door de AI")
    public void ikLaatEenReceptBeoordelen(String naam) {
        pagina.laatBeoordelenDoorAi(naam);
    }

    // ===== Dan: wat de gebruiker ziet =====

    @Dan("zie ik de volgende recepten")
    public void zieIkDeVolgendeRecepten(DataTable tabel) {
        assertThat(pagina.zichtbareRecepten()).containsExactlyInAnyOrderElementsOf(recepten(tabel));
    }

    @Dan("meldt de pagina dat er geen recepten zijn")
    public void meldtDePaginaDatErGeenReceptenZijn() {
        assertThat(pagina.zichtbareRecepten()).isEmpty();
        assertThat(pagina.legeLijstMelding()).isEqualTo("Er zijn geen recepten.");
    }

    @Dan("toont de receptenlijst de melding {string}")
    public void toontDeReceptenlijstDeMelding(String melding) {
        assertThat(pagina.lijstMelding()).isEqualTo(melding);
    }

    @Dan("toont het toevoegformulier de melding {string}")
    public void toontHetToevoegformulierDeMelding(String melding) {
        assertThat(pagina.toevoegMelding()).isEqualTo(melding);
    }

    @Dan("is het toevoegformulier leeggemaakt")
    public void isHetToevoegformulierLeeggemaakt() {
        assertThat(pagina.toevoegFormulier()).isEqualTo(new Recept("", ""));
    }

    @Dan("toont de zoekfunctie {string}")
    public void toontDeZoekfunctie(String resultaat) {
        assertThat(pagina.zoekresultaat()).isEqualTo(resultaat);
    }

    @Dan("toont het wijzigformulier de melding {string}")
    public void toontHetWijzigformulierDeMelding(String melding) {
        assertThat(pagina.wijzigMelding()).isEqualTo(melding);
    }

    @Dan("toont de pagina bij {string} een AI-beoordeling met een score tussen 1 en 10")
    public void toontDePaginaEenAiBeoordeling(String naam) {
        assertThat(pagina.aiFoutmelding(naam)).as("foutmelding op de pagina").isEmpty();
        assertThat(pagina.aiBeoordeling(naam).score()).isBetween(1, 10);
    }

    @Dan("bevat de AI-beoordeling van {string} een samenvatting en verbeterpunten")
    public void bevatDeAiBeoordelingTekst(String naam) {
        AiBeoordeling beoordeling = pagina.aiBeoordeling(naam);
        assertThat(beoordeling.samenvatting()).isNotBlank();
        assertThat(beoordeling.verbeterpunten()).isNotBlank();
    }

    // ===== Dan: wat de receptenservice daarna bewaard heeft =====

    @Dan("bevat de receptenservice de volgende recepten")
    public void bevatDeReceptenserviceDeVolgendeRecepten(DataTable tabel) {
        assertThat(SERVICE.alleRecepten()).extracting(ApiRecept::alsRecept)
                .containsExactlyInAnyOrderElementsOf(recepten(tabel));
    }

    @Dan("is het aantal recepten in de receptenservice {int}")
    public void isHetAantalReceptenInDeReceptenservice(int aantal) {
        assertThat(SERVICE.alleRecepten()).hasSize(aantal);
    }

    @Dan("heeft het recept {string} in de receptenservice nu naam {string} en beschrijving {string}")
    public void heeftHetReceptNuNaamEnBeschrijving(String origineleNaam, String naam, String beschrijving) {
        // Zelfde id: het recept is gewijzigd, niet vervangen door een nieuw.
        assertThat(SERVICE.zoek(idVan(origineleNaam)))
                .map(ApiRecept::alsRecept)
                .contains(new Recept(naam, beschrijving));
    }

    @Dan("bestaat het recept {string} niet meer in de receptenservice")
    public void bestaatHetReceptNietMeer(String naam) {
        assertThat(SERVICE.zoek(idVan(naam))).isEmpty();
    }

    // ===== Hulpmethodes =====

    private static List<Recept> recepten(DataTable tabel) {
        return tabel.asMaps().stream()
                .map(rij -> new Recept(rij.get("naam"), rij.get("beschrijving")))
                .toList();
    }

    private int idVan(String naam) {
        Integer id = ids.get(naam);
        assertThat(id).as("id van het recept %s uit een Gegeven-stap", naam).isNotNull();
        return id;
    }
}
