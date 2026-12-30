package seleniumtestngtests;

import org.testng.annotations.Test;
import org.testng.annotations.DataProvider;

public class DataProviderTest {

    @DataProvider(name = "loginData")
    public Object[][] getData() {

        return new Object[][] {
            {"user1", "pass1"},
            {"user2", "pass2"},
            {"user3", "pass3"}
        };
    }

    @Test(dataProvider = "loginData")
    public void loginTest(String username, String password) {

        System.out.println("Username: " + username);
        System.out.println("Password: " + password);
    }
}