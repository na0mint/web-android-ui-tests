package portfolio.pages.mobile;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.Rectangle;
import org.openqa.selenium.WebElement;

import java.util.Map;
import java.util.Optional;

public final class ArticleScreen extends WikipediaScreen {
    private static final By ARTICLE = id("page_contents_container");
    private static final By TITLE = AppiumBy.xpath("//*[@resource-id='pcs']"
            + "/android.view.View[1]/android.widget.TextView[1]");
    private static final By PAGE_ACTIONS = id("page_actions_tab_container");
    private static final int MAX_SCROLLS = 12;

    ArticleScreen(AndroidDriver driver) {
        super(driver);
        wait.until(ignored -> {
            dismissYearInReview();
            return isVisible(TITLE);
        });
    }

    public String title() {
        return visible(TITLE).getText();
    }

    public Optional<String> visibleSectionHeading(String sectionId) {
        int bottomOfReadingArea = visible(PAGE_ACTIONS).getRect().getY();
        return driver.findElements(AppiumBy.xpath("//*[@resource-id=" + literal(sectionId) + "]")).stream()
                .filter(WebElement::isDisplayed)
                .filter(element -> {
                    Rectangle bounds = element.getRect();
                    return bounds.getHeight() > 0 && bounds.getY() + bounds.getHeight() <= bottomOfReadingArea;
                })
                .map(WebElement::getText)
                .findFirst();
    }

    public Optional<String> scrollToSection(String sectionId) {
        Rectangle area = visible(ARTICLE).getRect();
        Map<String, Object> gesture = Map.of(
                "left", area.getX() + area.getWidth() / 8,
                "top", area.getY() + area.getHeight() / 6,
                "width", area.getWidth() * 3 / 4,
                "height", area.getHeight() * 2 / 3,
                "direction", "down",
                "percent", 0.62);

        for (int attempt = 0; attempt < MAX_SCROLLS; attempt++) {
            driver.executeScript("mobile: scrollGesture", gesture);
            Optional<String> heading = visibleSectionHeading(sectionId);
            if (heading.isPresent()) {
                return heading;
            }
        }
        return Optional.empty();
    }
}
