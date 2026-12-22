
package stepdefinitions;

import org.openqa.selenium.By;
import org.junit.Assert;

import hooks.Hooks;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;
import io.cucumber.java.en.Then;

public class HelloSteps {

    @Given("user is on the login page")
    public void loginPage() {

        System.out.println("Login page displayed");
    }

    @When("user enters username {string}")
    public void enterUsername(String username) {

        Hooks.driver.findElement(By.id("user-name"))
                   .sendKeys(username);
    }

    @When("user enters password {string}")
    public void enterPassword(String password) {

        Hooks.driver.findElement(By.id("password"))
                   .sendKeys(password);
    }

    @When("user clicks on login button")
    public void clickLogin() {

        Hooks.driver.findElement(By.id("login-button"))
                   .click();
    }

    @Then("login result should be {string}")
    public void verifyLogin(String result) {

        if (result.equals("success")) {

            Assert.assertTrue(
                Hooks.driver.getCurrentUrl().contains("inventory")
            );

            System.out.println("Login successful");

        } else {

            String error = Hooks.driver.findElement(
                By.cssSelector("[data-test='error']")
            ).getText();

            Assert.assertTrue(error.length() > 0);

            System.out.println("Login failed as expected");
        }
    }
}
