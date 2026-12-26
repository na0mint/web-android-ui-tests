package portfolio.pages.web;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public final class ProductPage extends ShopPage {
    private static final By TITLE = By.cssSelector(".product-name h1");
    private static final By MAIN_IMAGE = By.cssSelector(".product-essential .picture img");
    private static final By ADD_TO_CART = By.cssSelector(".add-to-cart-button");
    private static final By SUCCESS_NOTIFICATION = By.cssSelector("#bar-notification.success");
    private static final By NOTIFICATION_CART_LINK =
            By.cssSelector("#bar-notification.success a[href='/cart']");

    ProductPage(WebDriver driver) {
        super(driver);
        visible(TITLE);
    }

    public String title() {
        return visible(TITLE).getText();
    }

    public boolean hasLoadedProductImage() {
        return wait.until(browser -> {
            var image = browser.findElement(MAIN_IMAGE);
            return image.isDisplayed() && Integer.parseInt(image.getDomProperty("naturalWidth")) > 0;
        });
    }

    public String addToCart() {
        click(ADD_TO_CART);
        return visible(SUCCESS_NOTIFICATION).getText();
    }

    public CartPage openCartFromNotification() {
        click(NOTIFICATION_CART_LINK);
        return new CartPage(driver);
    }
}
