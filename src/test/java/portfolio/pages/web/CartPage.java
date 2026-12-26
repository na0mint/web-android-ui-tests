package portfolio.pages.web;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import static org.openqa.selenium.support.ui.ExpectedConditions.stalenessOf;

public final class CartPage extends ShopPage {
    private static final By HEADING = By.cssSelector(".page-title h1");
    private static final By CONTENT = By.cssSelector(".order-summary-content");
    private static final By PRODUCT_ROWS = By.cssSelector(".cart tbody tr");
    private static final By PRODUCT_NAME = By.cssSelector("a.product-name");
    private static final By QUANTITY = By.cssSelector("input.qty-input");
    private static final By REMOVE_ITEM = By.name("removefromcart");
    private static final By UPDATE_CART = By.name("updatecart");

    CartPage(WebDriver driver) {
        super(driver);
        visible(HEADING);
    }

    public String heading() {
        return visible(HEADING).getText();
    }

    public int quantityOf(String product) {
        return Integer.parseInt(productRow(product).findElement(QUANTITY).getDomProperty("value"));
    }

    public void remove(String product) {
        WebElement row = productRow(product);
        row.findElement(REMOVE_ITEM).click();
        click(UPDATE_CART);
        wait.until(stalenessOf(row));
    }

    public String content() {
        return visible(CONTENT).getText();
    }

    private WebElement productRow(String product) {
        return wait.withMessage("Cart row for product: " + product).until(browser ->
                browser.findElements(PRODUCT_ROWS).stream()
                        .filter(row -> row.findElements(PRODUCT_NAME).stream()
                                .anyMatch(link -> link.getText().equals(product)))
                        .findFirst()
                        .orElse(null));
    }
}
