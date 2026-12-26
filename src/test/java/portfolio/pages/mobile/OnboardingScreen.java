package portfolio.pages.mobile;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;

final class OnboardingScreen extends WikipediaScreen {
    private static final By FORWARD = AppiumBy.accessibilityId("Forward");
    private static final By SKIP = text("Skip");
    private static final By PRIVACY = text("Data & Privacy");
    private static final By LANGUAGES = text("Read in more than 300 languages");
    private static final By INTERESTS = text("Follow your curiosity");

    OnboardingScreen(AndroidDriver driver) {
        super(driver);
    }

    void completeFirstRun() {
        By firstScreen = wait.until(ignored -> {
            dismissYearInReview();
            if (isVisible(HomeScreen.NAVIGATION)) {
                return HomeScreen.NAVIGATION;
            }
            return isVisible(FORWARD) ? FORWARD : null;
        });
        if (firstScreen.equals(HomeScreen.NAVIGATION)) {
            return;
        }

        tap(FORWARD);
        visible(PRIVACY);
        tap(FORWARD);
        visible(LANGUAGES);
        tap(FORWARD);
        visible(INTERESTS);
        tap(SKIP);
    }
}
