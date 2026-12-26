package portfolio.tests.mobile;

import io.appium.java_client.android.AndroidDriver;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import portfolio.driver.AndroidDriverFactory;
import portfolio.pages.mobile.ArticleScreen;
import portfolio.pages.mobile.HomeScreen;
import portfolio.pages.mobile.SearchScreen;
import portfolio.reporting.FailureArtifacts;

import java.lang.reflect.Method;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

public final class WikipediaTest {
    private static final String MARS = "Mars";
    private static final String PHYSICAL_CHARACTERISTICS = "Physical_characteristics";
    private AndroidDriver driver;
    private HomeScreen home;

    @BeforeMethod
    public void launchWikipedia(Method test) {
        driver = AndroidDriverFactory.create();
        try {
            home = new HomeScreen(driver).ready();
        } catch (RuntimeException error) {
            FailureArtifacts.capture(driver, "WikipediaTest-" + test.getName() + "-setup");
            throw error;
        }
    }

    @AfterMethod(alwaysRun = true)
    public void closeSession(ITestResult result) {
        if (driver != null) {
            try {
                FailureArtifacts.capture(driver, result);
            } finally {
                driver.quit();
                driver = null;
            }
        }
    }

    @Test(description = "The home screen shows the main navigation")
    public void homeShowsMainNavigation() {
        assertEquals(home.homeTabLabel(), "Home", "Home tab label");
        assertEquals(home.searchTabLabel(), "Search", "Search tab label");
        assertEquals(home.moreTabLabel(), "More", "More tab label");
    }

    @DataProvider
    public Object[][] articleSearches() {
        return new Object[][]{
                {MARS, MARS},
                {"Saturn", "Saturn"}
        };
    }

    @Test(dataProvider = "articleSearches", description = "Typing a keyword shows a matching Wikipedia article")
    public void keywordReturnsArticle(String query, String expectedTitle) {
        SearchScreen search = home.openSearch().enterQuery(query);

        assertEquals(search.enteredQuery(), query, "Search field contains the typed keyword");
        assertEquals(search.resultTitle(expectedTitle), expectedTitle, "Article in search results");
    }

    @Test(description = "Opening a search result displays the article heading")
    public void searchResultOpensArticle() {
        ArticleScreen article = openMars();

        assertEquals(article.title(), MARS, "Heading displayed in the article");
    }

    @Test(description = "Scrolling reveals a section that starts below the reading viewport")
    public void scrollingRevealsArticleSection() {
        ArticleScreen article = openMars();
        assertTrue(article.visibleSectionHeading(PHYSICAL_CHARACTERISTICS).isEmpty(),
                "The section heading should start below the reading viewport");

        String heading = article.scrollToSection(PHYSICAL_CHARACTERISTICS).orElse("");
        assertEquals(heading, "Physical characteristics", "Section heading after scrolling down");
    }

    @Test(description = "A query without matching articles shows the empty-results message")
    public void unknownQueryShowsNoResults() {
        SearchScreen search = home.openSearch().enterQuery("zzqxnomatch58239");

        assertEquals(search.emptyResultsMessage(), "No results", "Search feedback for the unknown term");
    }

    private ArticleScreen openMars() {
        return home.openSearch().enterQuery(MARS).openArticle(MARS);
    }
}
