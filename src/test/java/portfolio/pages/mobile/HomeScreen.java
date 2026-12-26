package portfolio.pages.mobile;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;

import static org.openqa.selenium.support.ui.ExpectedConditions.or;
import static org.openqa.selenium.support.ui.ExpectedConditions.visibilityOfElementLocated;

public final class HomeScreen extends WikipediaScreen {
    static final By NAVIGATION = id("main_nav_bar");
    private static final By HOME_TAB = textWithin("main_nav_bar", "Home");
    private static final By SEARCH_TAB = textWithin("main_nav_bar", "Search");
    private static final By MORE_TAB = textWithin("main_nav_bar", "More");
    private static final By SEARCH_ENTRY = id("search_text_view");
    private static final By SEARCH_HINT = text("A Faster way to Search");
    private static final By CLOSE_HINT = AppiumBy.accessibilityId("Close");

    public HomeScreen(AndroidDriver driver) {
        super(driver);
    }

    public HomeScreen ready() {
        new OnboardingScreen(driver).completeFirstRun();
        wait.until(ignored -> {
            dismissYearInReview();
            return isVisible(NAVIGATION);
        });
        tap(HOME_TAB);
        return this;
    }

    public String homeTabLabel() {
        return visible(HOME_TAB).getText();
    }

    public String searchTabLabel() {
        return visible(SEARCH_TAB).getText();
    }

    public String moreTabLabel() {
        return visible(MORE_TAB).getText();
    }

    public SearchScreen openSearch() {
        tap(SEARCH_TAB);
        wait.until(or(visibilityOfElementLocated(SEARCH_HINT),
                visibilityOfElementLocated(SEARCH_ENTRY)));
        if (isVisible(SEARCH_HINT)) {
            tap(CLOSE_HINT);
        }
        tap(SEARCH_ENTRY);
        return new SearchScreen(driver);
    }

}
