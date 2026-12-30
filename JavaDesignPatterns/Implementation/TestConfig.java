
public class TestConfig {

    String browser;
    String url;
    int timeout;

    TestConfig(Builder b) {
        browser = b.browser;
        url = b.url;
        timeout = b.timeout;
    }

    static class Builder {

        String browser;
        String url;
        int timeout;

        Builder browser(String browser) {
            this.browser = browser;
            return this;
        }

        Builder url(String url) {
            this.url = url;
            return this;
        }

        Builder timeout(int timeout) {
            this.timeout = timeout;
            return this;
        }

        TestConfig build() {
            return new TestConfig(this);
        }
    }

    void display() {
        System.out.println("Browser: " + browser);
        System.out.println("URL: " + url);
        System.out.println("Timeout: " + timeout);
    }

    public static void main(String[] args) {

        TestConfig config1 = new TestConfig.Builder()
                .browser("Chrome")
                .url("https://www.google.com")
                .timeout(30)
                .build();

        TestConfig config2 = new TestConfig.Builder()
                .browser("Firefox")
                .url("https://www.amazon.com")
                .timeout(60)
                .build();

        System.out.println("Configuration 1:");
        config1.display();

        System.out.println("\nConfiguration 2:");
        config2.display();
    }
}
