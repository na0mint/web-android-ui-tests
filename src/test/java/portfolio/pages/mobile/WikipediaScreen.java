package portfolio.pages.mobile;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

import static org.openqa.selenium.support.ui.ExpectedConditions.elementToBeClickable;
import static org.openqa.selenium.support.ui.ExpectedConditions.visibilityOfElementLocated;
import static portfolio.config.TestConfig.timeout;
import static portfolio.config.TestConfig.value;

abstract class WikipediaScreen {
    private static final String YEAR_IN_REVIEW_ACTIVITY =
            ".yearinreview.presentation.YearInReviewOnboardingActivity";
    private static final By CLOSE_CAMPAIGN = AppiumBy.accessibilityId("Close");

    protected final AndroidDriver driver;
    protected final WebDriverWait wait;

    protected WikipediaScreen(AndroidDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, timeout("mobile.waitSeconds"));
        this.wait.pollingEvery(Duration.ofMillis(350));
        this.wait.ignoring(StaleElementReferenceException.class);
    }

    protected static By id(String name) {
        return AppiumBy.id(resourceId(name));
    }

    protected static By textWithin(String container, String label) {
        return AppiumBy.xpath("//*[@resource-id=" + literal(resourceId(container))
                + "]//*[@text=" + literal(label) + "]");
    }

    protected static By text(String label) {
        return AppiumBy.xpath("//*[@text=" + literal(label) + "]");
    }

    protected static String literal(String text) {
        if (!text.contains("\"")) {
            return "\"" + text + "\"";
        }
        return "concat(\"" + text.replace("\"", "\", '\"', \"") + "\")";
    }

    protected WebElement visible(By locator) {
        return wait.until(visibilityOfElementLocated(locator));
    }

    protected void tap(By locator) {
        wait.until(elementToBeClickable(locator)).click();
    }

    protected boolean isVisible(By locator) {
        return driver.findElements(locator).stream().anyMatch(WebElement::isDisplayed);
    }

    protected void dismissYearInReview() {
        if (driver.currentActivity().endsWith(YEAR_IN_REVIEW_ACTIVITY)) {
            driver.findElements(CLOSE_CAMPAIGN).stream()
                    .filter(WebElement::isDisplayed)
                    .findFirst()
                    .ifPresent(WebElement::click);
        }
    }

    private static String resourceId(String name) {
        return value("mobile.appPackage") + ":id/" + name;
    }
}
