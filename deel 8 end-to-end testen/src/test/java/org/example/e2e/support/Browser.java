package org.example.e2e.support;

import io.cucumber.java.Scenario;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriverException;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import java.util.List;
import java.util.logging.Filter;
import java.util.logging.Logger;
import java.util.stream.Stream;

/** Start en sluit Chrome voor elk scenario. */
public final class Browser {

    /**
     * Selenium kent het Chrome DevTools Protocol enkel voor de Chrome-versies
     * die bestonden toen het uitkwam, en waarschuwt bij elke start op een
     * nieuwere Chrome. De testen gebruiken CDP nergens, dus die ene waarschuwing
     * wordt gedempt. De harde verwijzing houdt de loggers vast: de LogManager
     * bewaart ze anders maar zwak, en dan verdwijnt de filter weer.
     */
    private static final List<Logger> CDP_LOGGERS = Stream.of(
                    "org.openqa.selenium.devtools.CdpVersionFinder",
                    "org.openqa.selenium.chromium.ChromiumDriver")
            .map(Logger::getLogger)
            .toList();
    private static final Filter ZONDER_CDP = regel -> regel.getMessage() == null || !regel.getMessage().contains("CDP");

    private Browser() {
    }

    public static WebDriver start() {
        CDP_LOGGERS.forEach(logger -> logger.setFilter(ZONDER_CDP));
        ChromeOptions opties = new ChromeOptions();
        opties.addArguments("--window-size=1400,1000");
        if (Testomgeving.headless()) {
            opties.addArguments("--headless=new");
        }
        return new ChromeDriver(opties);
    }

    /** Hangt bij een mislukt scenario een schermafbeelding aan het Cucumber-rapport. */
    public static void sluit(WebDriver driver, Scenario scenario) {
        if (driver == null) {
            return;
        }
        try {
            if (scenario.isFailed()) {
                byte[] foto = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
                scenario.attach(foto, "image/png", "Scherm bij de fout");
            }
        } catch (WebDriverException geenFoto) {
            // Bijvoorbeeld een open bevestigingsvenster: dan zonder schermafbeelding.
        } finally {
            driver.quit();
        }
    }
}
