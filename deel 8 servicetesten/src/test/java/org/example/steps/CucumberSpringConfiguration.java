package org.example.steps;

import io.cucumber.spring.CucumberContextConfiguration;
import org.example.LifeIsBananasApplication;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@CucumberContextConfiguration
@ActiveProfiles("test")
@SpringBootTest(
        classes = LifeIsBananasApplication.class,
        webEnvironment = SpringBootTest.WebEnvironment.NONE,
        properties = "spring.config.location=classpath:/application-test.yml"
)
public class CucumberSpringConfiguration {
}
