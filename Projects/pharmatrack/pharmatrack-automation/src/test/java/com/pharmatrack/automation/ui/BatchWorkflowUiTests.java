package com.pharmatrack.automation.ui;

import com.pharmatrack.automation.driver.DriverFactory;
import com.pharmatrack.automation.pages.*;
import com.pharmatrack.automation.utils.CsvDataReader;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

public class BatchWorkflowUiTests extends BaseUiTest {

    @DataProvider(name = "csvProducts")
    public Object[][] csvProducts() {
        return CsvDataReader.readCsv("testdata/products.csv");
    }

    @Test(groups = {"regression", "ui"}, dataProvider = "csvProducts",
            description = "Create medicines from CSV test data")
    public void createMedicinesFromCsv(String productCode, String name, String category, String dosageForm,
                                       String strength, String manufacturer, String storageCondition) {
        String uniqueCode = productCode + "-" + (System.currentTimeMillis() % 10000);

        LoginPage loginPage = new LoginPage(DriverFactory.getDriver()).open(baseUrl);
        loginPage.login("admin", "admin123");

        DashboardPage dashboard = new DashboardPage(DriverFactory.getDriver());
        ProductsPage productsPage = dashboard.goToProducts();
        productsPage.addMedicine(uniqueCode, name, category, dosageForm, strength, manufacturer, storageCondition);

        Assert.assertTrue(productsPage.isMedicineListed(uniqueCode),
                "Newly added medicine should be listed: " + uniqueCode);
    }

    @Test(groups = {"smoke", "regression", "ui"},
            description = "End-to-end UI workflow: create medicine, register batch, and approve via inspection")
    public void approveBatchEndToEndWorkflow() {
        String suffix = String.valueOf(System.currentTimeMillis() % 100000);
        String prodCode = "MED-UI-" + suffix;
        String batchNum = "BCH-UI-" + suffix;

        // Step 1: Admin creates medicine and registers manufacturing batch
        LoginPage loginPage = new LoginPage(DriverFactory.getDriver()).open(baseUrl);
        loginPage.login("admin", "admin123");

        DashboardPage adminDash = new DashboardPage(DriverFactory.getDriver());
        ProductsPage productsPage = adminDash.goToProducts();
        productsPage.addMedicine(prodCode, "Cefixime Trihydrate", "Antibiotic", "Tablet",
                "200 mg", "MediCore Labs", "15-25°C Dry Place");
        Assert.assertTrue(productsPage.isMedicineListed(prodCode));

        BatchesPage batchesPage = adminDash.goToBatches();
        batchesPage.registerBatch(batchNum, prodCode, 6000, "Plant A - Line 2");
        Assert.assertEquals(batchesPage.getBatchStatus(batchNum), "Pending Inspection");

        adminDash.signOut();

        // Step 2: Quality Inspector logs in and approves the batch
        loginPage.open(baseUrl);
        loginPage.login("inspector", "inspector123");

        DashboardPage inspectorDash = new DashboardPage(DriverFactory.getDriver());
        InspectionsPage inspectionsPage = inspectorDash.goToInspections();
        inspectionsPage.submitInspection(batchNum, "PASSED", "Potency and packaging integrity verified.");

        BatchesPage inspectorBatches = inspectorDash.goToBatches();
        Assert.assertEquals(inspectorBatches.getBatchStatus(batchNum), "Approved",
                "Batch status should update to Approved after passing inspection");
    }

    @Test(groups = {"regression", "ui"},
            description = "Verify rejected batches cannot be released for distribution")
    public void verifyRejectedBatchCannotBeDistributed() {
        String suffix = String.valueOf(System.currentTimeMillis() % 100000);
        String batchNum = "BCH-REJ-" + suffix;

        // Admin registers a batch
        LoginPage loginPage = new LoginPage(DriverFactory.getDriver()).open(baseUrl);
        loginPage.login("admin", "admin123");

        DashboardPage adminDash = new DashboardPage(DriverFactory.getDriver());
        BatchesPage batchesPage = adminDash.goToBatches();
        batchesPage.registerBatch(batchNum, "MED-1001", 3000, "Plant B - Line 1");
        adminDash.signOut();

        // Inspector rejects the batch
        loginPage.open(baseUrl);
        loginPage.login("inspector", "inspector123");

        DashboardPage inspectorDash = new DashboardPage(DriverFactory.getDriver());
        InspectionsPage inspectionsPage = inspectorDash.goToInspections();
        inspectionsPage.submitInspection(batchNum, "FAILED", "Contamination alert in sample.");
        inspectorDash.signOut();

        // Admin attempts to release the rejected batch for distribution
        loginPage.open(baseUrl);
        loginPage.login("admin", "admin123");

        DashboardPage adminCheckDash = new DashboardPage(DriverFactory.getDriver());
        BatchesPage adminBatches = adminCheckDash.goToBatches();
        Assert.assertEquals(adminBatches.getBatchStatus(batchNum), "Rejected");
        Assert.assertEquals(adminBatches.getDistributionStatus(batchNum), "Blocked");

        adminBatches.clickReleaseBatch(batchNum);
        String alert = adminCheckDash.getAlertBannerText();
        Assert.assertTrue(alert.contains("Distribution blocked") && alert.contains("Rejected"),
                "Expected distribution blocked message, got: " + alert);
        Assert.assertEquals(adminBatches.getDistributionStatus(batchNum), "Blocked");
    }
}
