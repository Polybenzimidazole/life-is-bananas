package org.example.e2e.pageobjects;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class ZoekFormulier extends PaginaHandelingen {

    public ZoekFormulier(WebDriver driver) {
        super(driver);
    }

    public void zoekOpId(String id) {
        typ(veld(By.id("search_id")), id);
        voerUit(() -> klik(By.id("search-recipe")));
    }

    public String zoekresultaat() {
        return tekst(By.id("zoek_resultaat"));
    }
}
