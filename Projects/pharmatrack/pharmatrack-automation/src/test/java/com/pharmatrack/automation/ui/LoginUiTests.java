package com.pharmatrack.automation.ui;

import com.pharmatrack.automation.driver.DriverFactory;
import com.pharmatrack.automation.pages.DashboardPage;
import com.pharmatrack.automation.pages.LoginPage;
import com.pharmatrack.automation.utils.CsvDataReader;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

public class LoginUiTests extends BaseUiTest {

    @DataProvider(name = "loginData")
    public Object[][] loginData() {
        return CsvDataReader.readCsv("testdata/logins.csv");
    }

    @Test(groups = {"smoke", "ui"}, description = "Verify valid administrator login navigates to dashboard")
    public void verifyValidAdminLogin() {
        LoginPage loginPage = new LoginPage(DriverFactory.getDriver()).open(baseUrl);
        loginPage.login("admin", "admin123");

        DashboardPage dashboard = new DashboardPage(DriverFactory.getDriver());
        Assert.assertTrue(dashboard.isDisplayed(), "Dashboard should be visible after valid login");
        Assert.assertEquals(dashboard.getCurrentUserRole(), "Administrator");
    }

    @Test(groups = {"smoke", "ui"}, description = "Verify invalid login displays an error message")
    public void verifyInvalidLoginShowsError() {
        LoginPage loginPage = new LoginPage(DriverFactory.getDriver()).open(baseUrl);
        loginPage.login("admin", "invalid-password");

        String error = loginPage.getErrorMessage();
        Assert.assertTrue(error.contains("Invalid username or password"),
                "Expected invalid credentials error message, got: " + error);
    }

    @Test(groups = {"regression", "ui"}, dataProvider = "loginData",
            description = "Data-driven login verification using CSV test data")
    public void verifyLoginMatrixFromCsv(String username, String password, String expectedSuccess, String expectedMessage) {
        LoginPage loginPage = new LoginPage(DriverFactory.getDriver()).open(baseUrl);
        loginPage.login(username, password);

        if (Boolean.parseBoolean(expectedSuccess)) {
            DashboardPage dashboard = new DashboardPage(DriverFactory.getDriver());
            Assert.assertTrue(dashboard.isDisplayed(), "Expected login to succeed for " + username);
        } else {
            Assert.assertTrue(loginPage.getErrorMessage().contains(expectedMessage),
                    "Expected error message containing: " + expectedMessage);
        }
    }
}
