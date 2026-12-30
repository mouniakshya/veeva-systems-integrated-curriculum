package seleniumtestngtests;

import java.io.*;
import java.util.*;

import org.testng.annotations.Test;
import org.testng.annotations.DataProvider;

public class CSVDataTest {

    @DataProvider(name = "csvData")
    public Object[][] readCSV() throws Exception {

        List<Object[]> data = new ArrayList<>();

        BufferedReader br = new BufferedReader(
            new FileReader("src/test/resources/login.csv")
        );

        String line;

        br.readLine(); // Skip header

        while ((line = br.readLine()) != null) {

            String[] values = line.split(",");

            data.add(new Object[] {
                values[0],
                values[1]
            });
        }

        br.close();

        return data.toArray(new Object[0][]);
    }

    @Test(dataProvider = "csvData")
    public void loginTest(String username, String password) {

        System.out.println("Username: " + username);
        System.out.println("Password: " + password);
    }
}