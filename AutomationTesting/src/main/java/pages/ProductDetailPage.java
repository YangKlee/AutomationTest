package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import base.BasePage;

/**
 * Page Object cho trang chi tiet san pham (/product_details/<id>).
 */
public class ProductDetailPage extends BasePage {

    private static final By PRODUCT_IMAGE = By.cssSelector(".view-product img");
    private static final By PRODUCT_INFO_BOX = By.cssSelector(".product-information");
    private static final By PRODUCT_NAME = By.cssSelector(".product-information h2");
    private static final By PRODUCT_CATEGORY = By.xpath("//div[@class='product-information']/p[starts-with(normalize-space(.),'Category:')]");
    private static final By PRODUCT_PRICE = By.cssSelector(".product-information > span > span");
    private static final By PRODUCT_AVAILABILITY = By.xpath("//div[@class='product-information']/p[b[contains(text(),'Availability')]]");
    private static final By PRODUCT_CONDITION = By.xpath("//div[@class='product-information']/p[b[contains(text(),'Condition')]]");
    private static final By PRODUCT_BRAND = By.xpath("//div[@class='product-information']/p[b[contains(text(),'Brand')]]");
    private static final By QUANTITY_INPUT = By.id("quantity");
    private static final By ADD_TO_CART_BUTTON = By.cssSelector(".product-information button.btn.btn-default.cart");

    public ProductDetailPage(WebDriver driver) {
        super(driver);
    }

    public boolean isProductDetailPageLoaded() {
        return waitForUrlContains("/product_details/") && isElementDisplayed(PRODUCT_INFO_BOX);
    }

    public String getProductName() {
        return getCleanText(PRODUCT_NAME);
    }

    public String getCategory() {
        return getCleanText(PRODUCT_CATEGORY);
    }

    public String getPrice() {
        return getCleanText(PRODUCT_PRICE);
    }

    public String getAvailability() {
        return getCleanText(PRODUCT_AVAILABILITY);
    }

    public String getCondition() {
        return getCleanText(PRODUCT_CONDITION);
    }

    public String getBrand() {
        return getCleanText(PRODUCT_BRAND);
    }

    public boolean isProductImageDisplayed() {
        return isElementDisplayed(PRODUCT_IMAGE);
    }

    public boolean isProductImageLoaded() {
        WebElement img = waitForVisibility(PRODUCT_IMAGE);
        try {
            wait.until(d -> isImageLoaded(img));
            return true;
        } catch (Exception e) {
            return isImageLoaded(img);
        }
    }

    public boolean isQuantityInputDisplayed() {
        return isElementDisplayed(QUANTITY_INPUT);
    }

    public boolean isAddToCartButtonDisplayed() {
        return isElementDisplayed(ADD_TO_CART_BUTTON);
    }
}
