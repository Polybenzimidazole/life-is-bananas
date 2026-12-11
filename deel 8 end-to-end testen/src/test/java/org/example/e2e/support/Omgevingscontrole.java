package org.example.e2e.support;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

/**
 * Controleert voor de eerste test of de receptenservice en de frontend
 * draaien. Zo faalt een vergeten start met één duidelijke melding, in plaats
 * van met een time-out in elk scenario.
 * De AI-microservice wordt alleen voor een live-scenario gecontroleerd.
 */
public final class Omgevingscontrole {

    private Omgevingscontrole() {
    }

    public static void controleer(ReceptenService service) {
        try {
            service.alleRecepten();
        } catch (RuntimeException e) {
            throw new IllegalStateException("De receptenservice antwoordt niet op " + Testomgeving.apiUrl()
                    + ". Start eerst de microservice van deel 7, bv. met"
                    + " mvn spring-boot:run -Dspring-boot.run.profiles=h2", e);
        }

        String viaFrontend = Testomgeving.frontendUrl() + "/api/recipes/all";
        int status = statusVan(viaFrontend);
        if (status != 200) {
            throw new IllegalStateException(viaFrontend + " gaf HTTP " + status
                    + ". De frontend draait wel, maar bereikt de receptenservice niet."
                    + " Kijk na of RECIPES_API_URL van de frontend naar " + Testomgeving.apiUrl() + " wijst.");
        }
    }

    public static void controleerAi() {
        String direct = Testomgeving.aiApiUrl() + "/ai/recipes/all";
        int status = statusVan(direct, "De AI-microservice antwoordt niet op " + Testomgeving.aiApiUrl()
                + ". Start eerst Deel 7 - AI Microservice (H2).");
        if (status != 200) {
            throw new IllegalStateException(direct + " gaf HTTP " + status
                    + ". Controleer de AI-microservice.");
        }

        String viaFrontend = Testomgeving.frontendUrl() + "/api/ai/recipes/all";
        status = statusVan(viaFrontend);
        if (status != 200) {
            throw new IllegalStateException(viaFrontend + " gaf HTTP " + status
                    + ". Kijk na of AI_API_URL van de frontend naar " + Testomgeving.aiApiUrl() + " wijst.");
        }
    }

    private static int statusVan(String url) {
        return statusVan(url, "De frontend antwoordt niet op " + Testomgeving.frontendUrl()
                + ". Start ze eerst met npm start in 'deel 7 frontend/deel 7 front-end/src/main'.");
    }

    private static int statusVan(String url, String foutmelding) {
        HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
        try {
            HttpRequest verzoek = HttpRequest.newBuilder(URI.create(url)).timeout(Duration.ofSeconds(10)).build();
            return http.send(verzoek, HttpResponse.BodyHandlers.discarding()).statusCode();
        } catch (IOException e) {
            throw new IllegalStateException(foutmelding, e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Onderbroken tijdens het controleren van " + url, e);
        }
    }
}
