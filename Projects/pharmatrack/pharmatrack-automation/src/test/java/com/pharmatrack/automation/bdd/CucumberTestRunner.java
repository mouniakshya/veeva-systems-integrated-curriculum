package com.pharmatrack.automation.bdd;

import com.pharmatrack.automation.listeners.TestExecutionListener;
import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

@Listeners(TestExecutionListener.class)
@CucumberOptions(
        features = "src/test/resources/features",
        glue = "com.pharmatrack.automation.bdd",
        plugin = {
                "pretty",
                "html:target/cucumber-reports/cucumber.html",
                "json:target/cucumber-reports/cucumber.json"
        }
)
@Test(groups = {"bdd", "regression"})
public class CucumberTestRunner extends AbstractTestNGCucumberTests {
}
