package portfolio.pages.web;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.net.URI;

import static org.openqa.selenium.support.ui.ExpectedConditions.elementToBeClickable;
import static org.openqa.selenium.support.ui.ExpectedConditions.visibilityOfElementLocated;
import static portfolio.config.TestConfig.timeout;

abstract class ShopPage {
    protected final WebDriver driver;
    protected final WebDriverWait wait;

    protected ShopPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, timeout("web.waitSeconds"));
    }

    protected WebElement visible(By locator) {
        return wait.until(visibilityOfElementLocated(locator));
    }

    protected void click(By locator) {
        wait.until(elementToBeClickable(locator)).click();
    }

    public String path() {
        return URI.create(driver.getCurrentUrl()).getPath();
    }

}
