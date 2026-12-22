package com.pharmatrack.automation.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class BatchesPage extends BasePage {

    private final By addBatchBtn = By.id("addBatchBtn");
    private final By batchNumberInput = By.id("batchNumber");
    private final By batchProductSelect = By.id("batchProductId");
    private final By batchQuantityInput = By.id("batchQuantity");
    private final By batchFacilityInput = By.id("batchFacility");
    private final By saveBatchBtn = By.id("saveBatchBtn");
    private final By batchesTable = By.id("batchesTable");

    public BatchesPage(WebDriver driver) {
        super(driver);
        waitVisible(batchesTable);
    }

    public void registerBatch(String batchNumber, String productCodePrefix, int quantity, String facility) {
        click(addBatchBtn);
        type(batchNumberInput, batchNumber);
        selectByVisibleTextContaining(batchProductSelect, productCodePrefix);
        type(batchQuantityInput, String.valueOf(quantity));
        type(batchFacilityInput, facility);
        click(saveBatchBtn);
        wait.until(ExpectedConditions.invisibilityOfElementLocated(By.id("batchModal")));
    }

    public String getBatchStatus(String batchNumber) {
        By cell = By.cssSelector("#batchesTable tbody tr[data-batch-number='" + batchNumber + "'] td:nth-child(7)");
        return getText(cell);
    }

    public String getDistributionStatus(String batchNumber) {
        By cell = By.cssSelector("#batchesTable tbody tr[data-batch-number='" + batchNumber + "'] td:nth-child(8)");
        return getText(cell);
    }

    public void clickReleaseBatch(String batchNumber) {
        By btn = By.cssSelector("#batchesTable tbody tr[data-batch-number='" + batchNumber + "'] .release-batch-btn");
        click(btn);
    }
}
