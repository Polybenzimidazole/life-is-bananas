package org.example.e2e.pageobjects;

import org.example.e2e.support.Browserwacht;
import org.example.e2e.support.Testomgeving;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

abstract class PaginaHandelingen {

    private static final By BEHEER = By.id("receptenbeheer");

    protected final WebDriver driver;

    protected PaginaHandelingen(WebDriver driver) {
        this.driver = driver;
    }

    /**
     * Voert een actie uit en wacht tot de pagina meldt dat ze afgehandeld is.
     * De teller wordt vóór de klik gelezen, zodat een snel antwoord niet
     * gemist kan worden.
     */
    protected void voerUit(Runnable actie) {
        voerUit(actie, Testomgeving.wachttijd());
    }

    protected void voerUit(Runnable actie, Duration wachttijd) {
        int voor = afgehandeld();
        actie.run();
        new Browserwacht(driver, wachttijd).until(d -> afgehandeld() > voor);
    }

    /** Voor Vue de pagina gemount heeft, bestaat het attribuut nog niet. */
    protected int afgehandeld() {
        String waarde = driver.findElement(BEHEER).getDomAttribute("data-afgehandeld");
        return waarde == null ? 0 : Integer.parseInt(waarde);
    }

    protected void klik(By locator) {
        wacht().until(ExpectedConditions.elementToBeClickable(locator)).click();
    }

    protected WebElement veld(By locator) {
        return wacht().until(ExpectedConditions.elementToBeClickable(locator));
    }

    /**
     * Maakt het veld leeg met het toetsenbord en typt daarna de tekst.
     * {@link WebElement#clear()} zou het veld wel leegmaken, maar zonder het
     * input-event waar v-model op wacht: Vue zou dan de oude waarde houden.
     */
    protected static void typ(WebElement veld, String tekst) {
        String huidig = veld.getDomProperty("value");
        if (huidig != null && !huidig.isEmpty()) {
            veld.sendKeys(Keys.END);
            veld.sendKeys(Keys.BACK_SPACE.toString().repeat(huidig.length()));
        }
        if (!tekst.isEmpty()) {
            veld.sendKeys(tekst);
        }
    }

    protected String tekst(By locator) {
        return wacht().until(ExpectedConditions.presenceOfElementLocated(locator)).getText();
    }

    protected String waarde(By locator) {
        String waarde = wacht().until(ExpectedConditions.presenceOfElementLocated(locator)).getDomProperty("value");
        return waarde == null ? "" : waarde;
    }

    protected String tekstIndienZichtbaar(By locator) {
        return driver.findElements(locator).stream().map(WebElement::getText).findFirst().orElse("");
    }

    protected WebDriverWait wacht() {
        return new Browserwacht(driver, Testomgeving.wachttijd());
    }
}
