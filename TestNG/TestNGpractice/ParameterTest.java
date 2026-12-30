package seleniumtestngtests;

import org.testng.annotations.Test;
import org.testng.annotations.Parameters;

public class ParameterTest {

    @Test
    @Parameters({"username", "password"})
    public void login(String username, String password) {

        System.out.println("Username: " + username);
        System.out.println("Password: " + password);
    }
}