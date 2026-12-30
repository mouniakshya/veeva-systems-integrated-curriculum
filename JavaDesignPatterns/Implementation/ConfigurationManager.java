
public class ConfigurationManager {

    private static ConfigurationManager instance =
            new ConfigurationManager();

    private ConfigurationManager() {
        System.out.println("Configuration Manager Created");
    }

    public static ConfigurationManager getInstance() {
        return instance;
    }

    public String getBrowser() {
        return "Chrome";
    }

    public String getURL() {
        return "https://www.google.com";
    }

    public int getTimeout() {
        return 30;
    }

    public static void main(String[] args) {

        ConfigurationManager obj1 =
                ConfigurationManager.getInstance();

        ConfigurationManager obj2 =
                ConfigurationManager.getInstance();

        System.out.println("Browser: " + obj1.getBrowser());
        System.out.println("URL: " + obj1.getURL());
        System.out.println("Timeout: " + obj1.getTimeout());

        System.out.println("Same Instance: " + (obj1 == obj2));
    }
}
