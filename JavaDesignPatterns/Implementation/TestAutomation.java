
public class TestAutomation {

    public static void main(String[] args) {

        // Singleton Pattern
        ConfigurationManager cm1 =
                ConfigurationManager.getInstance();

        ConfigurationManager cm2 =
                ConfigurationManager.getInstance();

        System.out.println("Same Instance: " + (cm1 == cm2));

        // Read configuration values
        String browser = cm1.getBrowser();
        String url = cm1.getURL();
        int timeout = cm1.getTimeout();

        // First TestConfig Object
        TestConfig config1 = new TestConfig.Builder()
                .browser(browser)
                .url(url)
                .timeout(timeout)
                .build();

        // Second TestConfig Object
        TestConfig config2 = new TestConfig.Builder()
                .browser("Firefox")
                .url("https://www.amazon.com")
                .timeout(60)
                .build();

        // Display first configuration
        System.out.println("\nTest Configuration 1:");
        config1.display();

        // Display second configuration
        System.out.println("\nTest Configuration 2:");
        config2.display();
    }
}
