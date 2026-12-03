package org.example.e2e.support;

import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriverException;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.function.Function;

/**
 * Een {@link WebDriverWait} die rustig blijft wachten terwijl Vue de pagina
 * opnieuw tekent.
 * <p>
 * Na elke actie vervangt Vue een deel van de pagina, bijvoorbeeld de hele
 * receptenlijst. Leest een wachtvoorwaarde net op dat ogenblik een element uit,
 * dan kan dat element verdwijnen voor ze klaar is. Selenium meldt dat als een
 * {@link StaleElementReferenceException}, maar recente chromedrivers soms ook
 * als een algemene fout ("does not belong to the document"). Beide betekenen
 * hier "de pagina is nog niet klaar": de wachtlus probeert gewoon opnieuw.
 * Dezelfde aanpak staat in de acceptatietesten van Project 1-4.
 */
public class Browserwacht extends WebDriverWait {

    private static final String LOSGEKOPPELD = "does not belong to the document";

    public Browserwacht(WebDriver driver, Duration tijdslimiet) {
        super(driver, tijdslimiet);
    }

    @Override
    public <V> V until(Function<? super WebDriver, V> voorwaarde) {
        return super.until(herprobeerBijHertekenen(voorwaarde));
    }

    /** {@code null} betekent voor de wachtlus "nog niet klaar". */
    private static <V> Function<WebDriver, V> herprobeerBijHertekenen(Function<? super WebDriver, V> voorwaarde) {
        return driver -> {
            try {
                return voorwaarde.apply(driver);
            } catch (StaleElementReferenceException hertekend) {
                return null;
            } catch (WebDriverException fout) {
                String bericht = fout.getMessage();
                if (bericht != null && bericht.contains(LOSGEKOPPELD)) {
                    return null;
                }
                throw fout;
            }
        };
    }
}
