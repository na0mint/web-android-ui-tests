package portfolio.pages.web;

import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import static org.openqa.selenium.support.ui.ExpectedConditions.alertIsPresent;
import static portfolio.config.TestConfig.url;

public final class HomePage extends ShopPage {
    private static final By SEARCH_FIELD = By.id("small-searchterms");
    private static final By SEARCH_BUTTON = By.cssSelector(".search-box-button");
    private static final By BOOKS_MENU = By.cssSelector(".top-menu > li > a[href='/books']");

    public HomePage(WebDriver driver) {
        super(driver);
    }

    public HomePage open() {
        driver.get(url("web.baseUrl").toString());
        visible(SEARCH_FIELD);
        return this;
    }

    public CatalogPage openBooks() {
        click(BOOKS_MENU);
        return new CatalogPage(driver);
    }

    public SearchPage search(String query) {
        WebElement search = visible(SEARCH_FIELD);
        search.click();
        search.clear();
        search.sendKeys(query);
        click(SEARCH_BUTTON);
        return new SearchPage(driver);
    }

    public String submitEmptySearch() {
        click(SEARCH_BUTTON);
        Alert alert = wait.until(alertIsPresent());
        String message = alert.getText();
        alert.accept();
        return message;
    }
}
