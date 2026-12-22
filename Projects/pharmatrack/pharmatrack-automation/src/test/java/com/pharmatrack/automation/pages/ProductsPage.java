package com.pharmatrack.automation.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class ProductsPage extends BasePage {

    private final By addProductBtn = By.id("addProductBtn");
    private final By productCodeInput = By.id("productCode");
    private final By productNameInput = By.id("productName");
    private final By productCategoryInput = By.id("productCategory");
    private final By productDosageFormInput = By.id("productDosageForm");
    private final By productStrengthInput = By.id("productStrength");
    private final By productManufacturerInput = By.id("productManufacturer");
    private final By productStorageInput = By.id("productStorageCondition");
    private final By saveProductBtn = By.id("saveProductBtn");
    private final By searchInput = By.id("productSearchInput");
    private final By searchBtn = By.id("productSearchBtn");
    private final By productsTable = By.id("productsTable");

    public ProductsPage(WebDriver driver) {
        super(driver);
        waitVisible(productsTable);
    }

    public void addMedicine(String code, String name, String category, String dosageForm,
                            String strength, String manufacturer, String storage) {
        click(addProductBtn);
        type(productCodeInput, code);
        type(productNameInput, name);
        type(productCategoryInput, category);
        type(productDosageFormInput, dosageForm);
        type(productStrengthInput, strength);
        type(productManufacturerInput, manufacturer);
        type(productStorageInput, storage);
        click(saveProductBtn);
        wait.until(ExpectedConditions.invisibilityOfElementLocated(By.id("productModal")));
    }

    public void search(String query) {
        type(searchInput, query);
        click(searchBtn);
    }

    public boolean isMedicineListed(String productCode) {
        By rowLocator = By.cssSelector("#productsTable tbody tr[data-product-code='" + productCode + "']");
        return waitVisible(rowLocator).isDisplayed();
    }
}
