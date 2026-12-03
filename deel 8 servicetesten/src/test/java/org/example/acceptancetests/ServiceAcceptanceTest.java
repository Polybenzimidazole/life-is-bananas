package org.example.acceptancetests;

import io.cucumber.junit.Cucumber;
import io.cucumber.junit.CucumberOptions;
import org.junit.runner.RunWith;

@RunWith(Cucumber.class)
@CucumberOptions(
        features = "classpath:features/service",
        glue = "org.example.steps",
        plugin = {"pretty", "summary", "html:target/cucumber-service-tests.html",
                "json:target/cucumber-service-tests.json"},
        monochrome = true
)
public class ServiceAcceptanceTest {
}
