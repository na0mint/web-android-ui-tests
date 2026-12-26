package portfolio.tests.web;

import org.openqa.selenium.WebDriver;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import portfolio.driver.ChromeDriverFactory;
import portfolio.pages.web.CartPage;
import portfolio.pages.web.CatalogPage;
import portfolio.pages.web.HomePage;
import portfolio.pages.web.ProductPage;
import portfolio.pages.web.SearchPage;
import portfolio.reporting.FailureArtifacts;

import java.lang.reflect.Method;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

public final class WebShopTest {
    private static final String BOOK = "Fiction";

    private WebDriver driver;
    private HomePage home;

    @BeforeClass
    public void resolveChromeDriver() {
        ChromeDriverFactory.resolveDriver();
    }

    @BeforeMethod
    public void openShop(Method test) {
        driver = ChromeDriverFactory.create();
        try {
            home = new HomePage(driver).open();
        } catch (RuntimeException error) {
            FailureArtifacts.capture(driver, "WebShopTest-" + test.getName() + "-setup");
            throw error;
        }
    }

    @AfterMethod(alwaysRun = true)
    public void closeBrowser(ITestResult result) {
        if (driver != null) {
            try {
                FailureArtifacts.capture(driver, result);
            } finally {
                driver.quit();
                driver = null;
            }
        }
    }

    @Test(description = "The Books menu opens the catalog and displays its products")
    public void booksMenuOpensCategory() {
        CatalogPage books = home.openBooks();

        assertEquals(books.path(), "/books", "Category URL");
        assertEquals(books.heading(), "Books", "Category title");
        assertTrue(books.productNames().contains(BOOK), "Expected Fiction in the Books catalog");
    }

    @DataProvider
    public Object[][] searchTerms() {
        return new Object[][]{
                {"fiction", BOOK},
                {"laptop", "14.1-inch Laptop"}
        };
    }

    @Test(dataProvider = "searchTerms", description = "Search returns the expected product")
    public void searchReturnsMatchingProduct(String query, String product) {
        SearchPage search = home.search(query);

        assertEquals(search.heading(), "Search", "Search page title");
        assertEquals(search.submittedQuery(), query, "Search field retains the submitted term");
        assertTrue(search.productNames().contains(product), "Expected search result: " + product);
    }

    @Test(description = "An unknown query shows the empty-results message")
    public void unknownQueryShowsNoResults() {
        SearchPage search = home.search("zzqxnomatch58239");

        assertEquals(search.emptyResultsMessage(), "No products were found that matched your criteria.");
        assertFalse(search.hasProductCards(), "Search must not display products for the unknown term");
    }

    @Test(description = "The search form asks for a keyword when submitted empty")
    public void emptySearchShowsValidation() {
        assertEquals(home.submitEmptySearch(), "Please enter some search keyword");
        assertEquals(home.path(), "/", "The invalid submission should leave the shopper on the home page");
    }

    @Test(description = "A product link opens the correct detail page with its image")
    public void catalogProductOpensDetails() {
        ProductPage product = home.openBooks().openProduct(BOOK);

        assertEquals(product.path(), "/fiction", "Product URL");
        assertEquals(product.title(), BOOK, "Product name on the detail page");
        assertTrue(product.hasLoadedProductImage(), "The product image should load and be visible");
    }

    @Test(description = "A product added from its details appears in the guest cart")
    public void productCanBeAddedToCart() {
        ProductPage product = home.openBooks().openProduct(BOOK);

        assertTrue(product.addToCart().contains("The product has been added to your shopping cart"),
                "Expected the add-to-cart confirmation");
        CartPage cart = product.openCartFromNotification();
        assertEquals(cart.heading(), "Shopping cart", "Cart title");
        assertEquals(cart.quantityOf(BOOK), 1, "The selected book should appear once in the cart");
    }

    @Test(description = "Removing the only product restores an empty guest cart")
    public void productCanBeRemovedFromCart() {
        ProductPage product = home.openBooks().openProduct(BOOK);
        product.addToCart();
        CartPage cart = product.openCartFromNotification();
        assertEquals(cart.quantityOf(BOOK), 1, "Precondition: the selected book is in the cart");

        cart.remove(BOOK);

        assertEquals(cart.content(), "Your Shopping Cart is empty!", "Cart state after removal");
    }
}
