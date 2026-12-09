package org.example.e2e.pageobjects;

import org.example.e2e.support.Recept;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class ToevoegFormulier extends PaginaHandelingen {

    public ToevoegFormulier(WebDriver driver) {
        super(driver);
    }

    public void voegReceptToe(String naam, String beschrijving) {
        typ(veld(By.id("name")), naam);
        typ(veld(By.id("description")), beschrijving);
        voerUit(() -> klik(By.id("add-recipe")));
    }

    public String toevoegMelding() {
        return tekst(By.id("resultaat_toevoeging"));
    }

    /** Wat er nog in de velden van het toevoegformulier staat. */
    public Recept toevoegFormulier() {
        return new Recept(waarde(By.id("name")), waarde(By.id("description")));
    }
}
