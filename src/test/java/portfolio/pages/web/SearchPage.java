package portfolio.pages.web;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public final class SearchPage extends CatalogPage {
    private static final By QUERY = By.id("Q");
    private static final By EMPTY_RESULTS = By.cssSelector(".search-results .result");

    SearchPage(WebDriver driver) {
        super(driver);
    }

    public String submittedQuery() {
        return visible(QUERY).getDomProperty("value");
    }

    public String emptyResultsMessage() {
        return visible(EMPTY_RESULTS).getText();
    }
}
