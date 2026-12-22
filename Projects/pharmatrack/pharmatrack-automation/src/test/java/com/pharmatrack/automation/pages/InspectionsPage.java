package com.pharmatrack.automation.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class InspectionsPage extends BasePage {

    private final By openInspectionModalBtn = By.id("openInspectionModalBtn");
    private final By inspectionBatchSelect = By.id("inspectionBatchId");
    private final By inspectionResultSelect = By.id("inspectionResult");
    private final By inspectionRemarksInput = By.id("inspectionRemarks");
    private final By submitInspectionBtn = By.id("submitInspectionBtn");
    private final By inspectionsTable = By.id("inspectionsTable");

    public InspectionsPage(WebDriver driver) {
        super(driver);
        waitVisible(inspectionsTable);
    }

    public void submitInspection(String batchNumber, String resultValue, String remarks) {
        click(openInspectionModalBtn);
        waitVisible(By.id("inspectionModal"));
        selectByVisibleTextContaining(inspectionBatchSelect, batchNumber);
        selectByValue(inspectionResultSelect, resultValue);
        type(inspectionRemarksInput, remarks);
        click(submitInspectionBtn);
        wait.until(ExpectedConditions.invisibilityOfElementLocated(By.id("inspectionModal")));
    }
}
