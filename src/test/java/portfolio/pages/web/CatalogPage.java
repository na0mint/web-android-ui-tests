package portfolio.pages.web;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;

import static org.openqa.selenium.support.ui.ExpectedConditions.visibilityOfAllElementsLocatedBy;

public class CatalogPage extends ShopPage {
    private static final By HEADING = By.cssSelector(".page-title h1");
    private static final By PRODUCT_LINKS = By.cssSelector(".product-grid .product-title a");

    CatalogPage(WebDriver driver) {
        super(driver);
        visible(HEADING);
    }

    public String heading() {
        return visible(HEADING).getText();
    }

    public List<String> productNames() {
        return wait.until(visibilityOfAllElementsLocatedBy(PRODUCT_LINKS)).stream()
                .map(WebElement::getText)
                .toList();
    }

    public ProductPage openProduct(String name) {
        WebElement product = wait.withMessage("Visible catalog product: " + name).until(browser ->
                browser.findElements(PRODUCT_LINKS).stream()
                        .filter(link -> link.isDisplayed() && link.getText().equals(name))
                        .findFirst()
                        .orElse(null));
        product.click();
        return new ProductPage(driver);
    }

    public boolean hasProductCards() {
        return driver.findElements(PRODUCT_LINKS).stream().anyMatch(WebElement::isDisplayed);
    }
}
