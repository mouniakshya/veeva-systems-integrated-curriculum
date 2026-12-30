package seleniumtestngtests;
import org.testng.annotations.*;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;

public class logintest{

    WebDriver driver;

    @BeforeMethod
    public void setup() {
        driver = new ChromeDriver();
        driver.manage().window().maximize();
    }

    @Test
    public void googleTest() {
        driver.get("https://www.google.com");
        System.out.println(driver.getTitle());
    }

    @Test
    public void amazonTest() {
        driver.get("https://www.amazon.in");
        System.out.println(driver.getTitle());
    }

    @AfterMethod
    public void closeBrowser() {
        driver.quit();
    }
}