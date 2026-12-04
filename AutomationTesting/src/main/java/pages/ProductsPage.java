package pages;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import base.BasePage;
import utils.ConfigReader;

/**
 * Page Object cho trang danh sach san pham (/products) va ket qua tim kiem (/products?search=...).
 */
public class ProductsPage extends BasePage {

    private static final By PAGE_HEADING = By.cssSelector(".features_items h2.title");
    private static final By SEARCH_INPUT = By.id("search_product");
    private static final By SUBMIT_SEARCH_BUTTON = By.id("submit_search");

    private static final By PRODUCT_CARD_ITEMS = By.cssSelector(".features_items .product-image-wrapper");
    private static final By CARD_IMAGE = By.cssSelector(".productinfo img");
    private static final By CARD_PRICE = By.cssSelector(".productinfo h2");
    private static final By CARD_NAME = By.cssSelector(".productinfo p");
    private static final By CARD_VIEW_PRODUCT_LINK = By.cssSelector(".choose a[href^='/product_details/']");

    /**
     * DTO luu thong tin tom tat cua mot san pham hien thi tren danh sach.
     */
    public static final class ProductSummary {
        private final String name;
        private final String price;
        private final String imageSrc;
        private final boolean imageDisplayed;
        private final boolean viewProductDisplayed;
        private final String viewProductHref;

        public ProductSummary(String name, String price, String imageSrc,
                              boolean imageDisplayed, boolean viewProductDisplayed, String viewProductHref) {
            this.name = name;
            this.price = price;
            this.imageSrc = imageSrc;
            this.imageDisplayed = imageDisplayed;
            this.viewProductDisplayed = viewProductDisplayed;
            this.viewProductHref = viewProductHref;
        }

        public String getName() { return name; }
        public String getPrice() { return price; }
        public String getImageSrc() { return imageSrc; }
        public boolean isImageDisplayed() { return imageDisplayed; }
        public boolean isViewProductDisplayed() { return viewProductDisplayed; }
        public String getViewProductHref() { return viewProductHref; }
    }

    public ProductsPage(WebDriver driver) {
        super(driver);
    }

    public ProductsPage open() {
        openUrl(ConfigReader.getBaseUrl() + "/products");
        return this;
    }

    // ==================== SEARCH BAR ACTIONS ====================

    public boolean isSearchInputVisible() {
        return isElementDisplayed(SEARCH_INPUT);
    }

    public ProductsPage searchProduct(String keyword) {
        setText(SEARCH_INPUT, keyword);
        safeClick(SUBMIT_SEARCH_BUTTON);
        try {
            new WebDriverWait(driver, Duration.ofSeconds(8))
                    .until(ExpectedConditions.urlContains("search="));
        } catch (TimeoutException ignored) {
            openUrl(ConfigReader.getBaseUrl() + "/products");
            setText(SEARCH_INPUT, keyword);
            safeClick(SUBMIT_SEARCH_BUTTON);
            try {
                new WebDriverWait(driver, Duration.ofSeconds(8))
                        .until(ExpectedConditions.urlContains("search="));
            } catch (TimeoutException ignored2) {
            }
        }
        waitForPageLoaded();
        recoverFromHeavyLoadPage(driver.getCurrentUrl());
        hideAds();
        return new ProductsPage(driver);
    }

    // ==================== PAGE STATE & PRODUCT LIST ====================

    public String getPageHeading() {
        return getCleanText(PAGE_HEADING);
    }

    public boolean isAllProductsPageVisible() {
        return waitForUrlContains("/products") && "ALL PRODUCTS".equalsIgnoreCase(getPageHeading());
    }

    public boolean isSearchedProductsPageVisible() {
        waitForVisibility(PAGE_HEADING);
        return "SEARCHED PRODUCTS".equalsIgnoreCase(getPageHeading());
    }

    public List<ProductSummary> getAllProductSummaries() {
        waitForVisibility(PAGE_HEADING);
        hideAds();
        List<WebElement> cards = driver.findElements(PRODUCT_CARD_ITEMS);
        List<ProductSummary> summaries = new ArrayList<>(cards.size());
        for (WebElement card : cards) {
            summaries.add(buildProductSummary(card));
        }
        return summaries;
    }

    public ProductSummary getProductSummaryByIndex(int index) {
        waitForVisibility(PAGE_HEADING);
        hideAds();
        List<WebElement> cards = driver.findElements(PRODUCT_CARD_ITEMS);
        if (index < 0 || index >= cards.size()) {
            throw new IndexOutOfBoundsException(
                    "Index san pham khong hop le: " + index + " (tong so san pham: " + cards.size() + ")");
        }
        return buildProductSummary(cards.get(index));
    }

    private ProductSummary buildProductSummary(WebElement card) {
        WebElement nameEl = card.findElement(CARD_NAME);
        scrollToElement(nameEl);
        String name = getCleanText(nameEl);
        String price = getCleanText(card.findElement(CARD_PRICE));

        WebElement imgEl = card.findElement(CARD_IMAGE);
        scrollToElement(imgEl);
        boolean imgDisplayed = waitUntilImageVisible(imgEl, 8);
        String imgSrc = imgEl.getAttribute("src");

        WebElement viewLink = card.findElement(CARD_VIEW_PRODUCT_LINK);
        scrollToElement(viewLink);
        boolean viewDisplayed = viewLink.isDisplayed();
        String viewHref = viewLink.getAttribute("href");

        return new ProductSummary(
                name,
                price,
                imgSrc != null ? imgSrc.trim() : "",
                imgDisplayed,
                viewDisplayed,
                viewHref != null ? viewHref.trim() : ""
        );
    }

    public int getProductCount() {
        waitForVisibility(PAGE_HEADING);
        hideAds();
        return driver.findElements(PRODUCT_CARD_ITEMS).size();
    }

    public ProductDetailPage openProductDetailByIndex(int index) {
        waitForVisibility(PAGE_HEADING);
        hideAds();
        List<WebElement> cards = driver.findElements(PRODUCT_CARD_ITEMS);
        if (index < 0 || index >= cards.size()) {
            throw new IndexOutOfBoundsException(
                    "Index san pham khong hop le: " + index + " (tong so san pham: " + cards.size() + ")");
        }
        WebElement viewLink = cards.get(index).findElement(CARD_VIEW_PRODUCT_LINK);
        clickLinkWithVignetteGuard(viewLink);
        return new ProductDetailPage(driver);
    }
}
