package com.pharmatrack.automation.ui;

import com.pharmatrack.automation.config.ConfigReader;
import com.pharmatrack.automation.driver.DriverFactory;
import com.pharmatrack.automation.listeners.TestExecutionListener;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Listeners;

@Listeners(TestExecutionListener.class)
public abstract class BaseUiTest {

    protected String baseUrl;

    @BeforeMethod(alwaysRun = true)
    public void setUpBrowser() {
        baseUrl = ConfigReader.baseUrl();
        DriverFactory.initDriver();
    }

    @AfterMethod(alwaysRun = true)
    public void tearDownBrowser() {
        DriverFactory.quitDriver();
    }
}
