package com.pharmatrack.automation.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class DashboardPage extends BasePage {

    private final By pageTitle = By.id("pageTitle");
    private final By currentUserName = By.id("currentUserName");
    private final By currentUserRole = By.id("currentUserRole");
    private final By logoutBtn = By.id("logoutBtn");
    private final By appAlert = By.id("appAlert");

    private final By navProducts = By.id("navProducts");
    private final By navBatches = By.id("navBatches");
    private final By navInspections = By.id("navInspections");

    public DashboardPage(WebDriver driver) {
        super(driver);
    }

    public boolean isDisplayed() {
        waitVisible(pageTitle);
        wait.until(d -> !"-".equals(getText(currentUserRole)));
        return true;
    }

    public String getCurrentUserName() {
        return getText(currentUserName);
    }

    public String getCurrentUserRole() {
        return getText(currentUserRole);
    }

    public String getAlertBannerText() {
        return getText(appAlert);
    }

    public ProductsPage goToProducts() {
        isDisplayed();
        click(navProducts);
        return new ProductsPage(driver);
    }

    public BatchesPage goToBatches() {
        isDisplayed();
        click(navBatches);
        return new BatchesPage(driver);
    }

    public InspectionsPage goToInspections() {
        isDisplayed();
        click(navInspections);
        return new InspectionsPage(driver);
    }

    public LoginPage signOut() {
        click(logoutBtn);
        waitVisible(By.id("loginBtn"));
        return new LoginPage(driver);
    }
}
