package org.example.e2e.support;

import java.time.Duration;

/**
 * Waar de end-to-end-testen de toepassing vinden.
 * <p>
 * Zonder instellingen gaan de testen uit van de standaardpoorten van deel 7:
 * de frontend op 5000, de receptenmicroservice op 8085 en de AI-microservice
 * op 8086. Elke waarde is te
 * overschrijven met een systeemeigenschap, in IntelliJ als VM-optie
 * ({@code -De2e.headless=true}) of op de Maven-commandolijn.
 */
public final class Testomgeving {

    private Testomgeving() {
    }

    /** Het adres van de Node.js/Express-frontend. */
    public static String frontendUrl() {
        return zonderSlashAchteraan(eigenschap("e2e.frontend.url", "http://localhost:5000"));
    }

    /**
     * Het adres van de receptenmicroservice zelf. De testen zetten daar hun
     * gegevens klaar en controleren er wat de frontend bewaard heeft.
     * Dit moet dezelfde service zijn waar de frontend naar doorstuurt.
     */
    public static String apiUrl() {
        return zonderSlashAchteraan(eigenschap("e2e.api.url", "http://localhost:8085"));
    }

    /** Het adres van de afzonderlijke AI-microservice. */
    public static String aiApiUrl() {
        return zonderSlashAchteraan(eigenschap("e2e.ai.api.url", "http://localhost:8086"));
    }

    /** Draait Chrome onzichtbaar? Handig op een buildserver. */
    public static boolean headless() {
        return Boolean.parseBoolean(eigenschap("e2e.headless", "false"));
    }

    /** Hoe lang de testen wachten tot de pagina klaar is met een actie. */
    public static Duration wachttijd() {
        return Duration.ofSeconds(Long.parseLong(eigenschap("e2e.wachttijd", "10")));
    }

    /** Een AI-beoordeling via OpenAI duurt beduidend langer. */
    public static Duration aiWachttijd() {
        return Duration.ofSeconds(Long.parseLong(eigenschap("e2e.ai.wachttijd", "90")));
    }

    /**
     * Maven vult een niet-ingevulde eigenschap in als de letterlijke tekst
     * {@code ${naam}}; die telt hier als niet ingevuld.
     */
    private static String eigenschap(String naam, String standaardwaarde) {
        String waarde = System.getProperty(naam);
        if (waarde == null || waarde.isBlank() || waarde.startsWith("${")) {
            return standaardwaarde;
        }
        return waarde.trim();
    }

    private static String zonderSlashAchteraan(String url) {
        return url.replaceAll("/+$", "");
    }
}
