package portfolio.pages.mobile;

import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

public final class SearchScreen extends WikipediaScreen {
    private static final By QUERY = id("search_src_text");
    private static final By EMPTY_RESULTS = textWithin("fragment_search_results", "No results");

    SearchScreen(AndroidDriver driver) {
        super(driver);
        visible(QUERY);
    }

    public SearchScreen enterQuery(String query) {
        WebElement input = visible(QUERY);
        input.click();
        input.clear();
        input.sendKeys(query);
        return this;
    }

    public String enteredQuery() {
        return visible(QUERY).getText();
    }

    public String resultTitle(String title) {
        return visible(result(title)).getText();
    }

    public ArticleScreen openArticle(String title) {
        tap(result(title));
        return new ArticleScreen(driver);
    }

    public String emptyResultsMessage() {
        return visible(EMPTY_RESULTS).getText();
    }

    private static By result(String title) {
        return textWithin("fragment_search_results", title);
    }
}
