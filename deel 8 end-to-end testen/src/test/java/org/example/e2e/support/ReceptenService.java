package org.example.e2e.support;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Praat rechtstreeks met de REST-API van de receptenmicroservice, buiten de
 * browser om.
 * <p>
 * De scenario's gebruiken dit om hun begintoestand klaar te zetten
 * ("Gegeven ...") en om na een klik in de browser na te gaan of de wijziging
 * echt in de service terechtkwam ("Dan bewaart de receptenservice ..."). Wat
 * er getest wordt, gebeurt zelf altijd via de browser.
 */
public class ReceptenService {

    /** Een recept zoals de API het teruggeeft. */
    public record ApiRecept(int id, String name, String description) {
        public Recept alsRecept() {
            return new Recept(name, description);
        }
    }

    private static final Duration TIMEOUT = Duration.ofSeconds(10);

    private final String basisUrl;
    private final HttpClient http = HttpClient.newBuilder().connectTimeout(TIMEOUT).build();
    private final ObjectMapper json = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    public ReceptenService(String basisUrl) {
        this.basisUrl = basisUrl;
    }

    public List<ApiRecept> alleRecepten() {
        return leesJson(verstuur(verzoek("/recipes/all").GET().build()), new TypeReference<>() { });
    }

    public ApiRecept voegToe(Recept recept) {
        String body = schrijfJson(Map.of("name", recept.naam(), "description", recept.beschrijving()));
        HttpRequest verzoek = verzoek("/recipes/add")
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();
        return leesJson(verstuur(verzoek), new TypeReference<>() { });
    }

    /** De service antwoordt op een onbekend id met 200 en een lege body. */
    public Optional<ApiRecept> zoek(int id) {
        String body = verstuur(verzoek("/recipes/" + id).GET().build());
        if (body.isBlank()) {
            return Optional.empty();
        }
        return Optional.of(leesJson(body, new TypeReference<>() { }));
    }

    public void verwijder(int id) {
        verstuur(verzoek("/recipes/delete/" + id).DELETE().build());
    }

    public void verwijderAlles() {
        alleRecepten().forEach(recept -> verwijder(recept.id()));
    }

    private HttpRequest.Builder verzoek(String pad) {
        return HttpRequest.newBuilder(URI.create(basisUrl + pad)).timeout(TIMEOUT);
    }

    private String verstuur(HttpRequest verzoek) {
        HttpResponse<String> antwoord;
        try {
            antwoord = http.send(verzoek, HttpResponse.BodyHandlers.ofString());
        } catch (IOException e) {
            throw new IllegalStateException("De receptenservice is niet bereikbaar op " + basisUrl
                    + ". Draait de microservice van deel 7?", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Onderbroken tijdens " + verzoek.method() + " " + verzoek.uri(), e);
        }
        if (antwoord.statusCode() >= 300) {
            throw new IllegalStateException(verzoek.method() + " " + verzoek.uri()
                    + " gaf HTTP " + antwoord.statusCode() + ": " + antwoord.body());
        }
        return antwoord.body();
    }

    private <T> T leesJson(String body, TypeReference<T> type) {
        try {
            return json.readValue(body, type);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Onverwacht antwoord van de receptenservice: " + body, e);
        }
    }

    private String schrijfJson(Object waarde) {
        try {
            return json.writeValueAsString(waarde);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException(e);
        }
    }
}
