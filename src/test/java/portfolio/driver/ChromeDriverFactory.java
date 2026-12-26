package portfolio.driver;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.PageLoadStrategy;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import static portfolio.config.TestConfig.timeout;
import static portfolio.config.TestConfig.value;

public final class ChromeDriverFactory {
    private ChromeDriverFactory() {
    }

    public static void resolveDriver() {
        WebDriverManager.chromedriver().setup();
    }

    public static ChromeDriver create() {
        ChromeOptions options = new ChromeOptions();
        options.setPageLoadStrategy(PageLoadStrategy.EAGER);
        options.setPageLoadTimeout(timeout("web.pageLoadSeconds"));
        options.addArguments("--window-size=1440,1000", "--lang=en-US");
        if (Boolean.parseBoolean(value("web.headless"))) {
            options.addArguments("--headless=new");
        }
        return new ChromeDriver(options);
    }
}
