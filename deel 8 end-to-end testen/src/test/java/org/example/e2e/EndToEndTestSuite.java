package org.example.e2e;

import org.junit.platform.suite.api.ConfigurationParameter;
import org.junit.platform.suite.api.IncludeEngines;
import org.junit.platform.suite.api.SelectClasspathResource;
import org.junit.platform.suite.api.Suite;

import static io.cucumber.junit.platform.engine.Constants.GLUE_PROPERTY_NAME;
import static io.cucumber.junit.platform.engine.Constants.PLUGIN_PROPERTY_NAME;

/**
 * Draait alle end-to-end-scenario's uit src/test/resources/features.
 * <p>
 * Deze testen hebben een draaiende receptenmicroservice en frontend nodig: start
 * die eerst (zie README.md) en draai daarna deze klasse vanuit IntelliJ, of
 * {@code mvn verify} vanuit deze map.
 * <p>
 * De scenario's met {@code @live} roepen OpenAI aan en zijn standaard
 * uitgeschakeld in junit-platform.properties.
 */
@Suite
@IncludeEngines("cucumber")
@SelectClasspathResource("features")
@ConfigurationParameter(key = GLUE_PROPERTY_NAME, value = "org.example.e2e.steps")
@ConfigurationParameter(key = PLUGIN_PROPERTY_NAME, value = "pretty, summary, "
        + "html:target/cucumber-reports/end-to-end.html, json:target/cucumber-reports/end-to-end.json")
public class EndToEndTestSuite {
}
