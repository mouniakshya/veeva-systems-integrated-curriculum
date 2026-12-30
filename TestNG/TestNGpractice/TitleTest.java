package seleniumtestngtests;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.testng.Assert;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

public class TitleTest {

    @Test
    public void checkGoogle() {
        WebDriver driver = new ChromeDriver();
        driver.get("https://google.com");

        // 1. Hard Assertion (stops test immediately if title fails)
        Assert.assertEquals(driver.getTitle(), "Google");

        // 2. Soft Assertions (checks both elements even if one fails)
        SoftAssert softAssert = new SoftAssert();
        softAssert.assertTrue(driver.findElement(By.name("q")).isDisplayed());
        softAssert.assertTrue(driver.findElement(By.linkText("Gmail")).isDisplayed());

        driver.quit();

        // 3. Report any soft assertion failures
        softAssert.assertAll();
    }
}
