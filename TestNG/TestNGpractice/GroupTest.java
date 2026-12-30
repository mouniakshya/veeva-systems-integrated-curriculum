package seleniumtestngtests;

import org.testng.annotations.Test;

public class GroupTest {

    @Test(groups = {"smoke"})
    public void login() {
        System.out.println("Login Test");
    }

    @Test(groups = {"regression"})
    public void payment() {
        System.out.println("Payment Test");
    }

    @Test(groups = {"regression"})
    public void search() {
        System.out.println("Search Test");
    }

    @Test(groups = {"smoke", "regression"})
    public void logout() {
        System.out.println("Logout Test");
    }
}