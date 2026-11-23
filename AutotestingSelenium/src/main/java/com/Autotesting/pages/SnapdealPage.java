package com.Autotesting.pages;

import java.time.Duration;
import java.util.List;
import java.util.Set;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import com.Autotesting.base.ValidateHelper;

public class SnapdealPage {

    private WebDriver driver;
    private ValidateHelper validateHelper;
    private WebDriverWait wait;
    private String originalWindow;

    public static final String PAGE_URL = "https://www.snapdeal.com";

    private By searchBox = By.xpath("//input[@id='inputValEnter' or @name='keyword']");
    private By productItems = By.xpath("//picture[@class='picture-elem'] | //div[contains(@class,'product-tuple-listing')]//a | //p[@class='product-title']");
    private By addToCartBtn = By.xpath("//*[@id='add-cart-button-id'] | //span[contains(text(),'ADD TO CART')] | //div[contains(@class,'add-to-cart')]");
    private By cartBtn = By.xpath("//a[contains(@class,'cartBtn')] | //div[contains(@class,'cart-heading')] | //span[contains(text(),'Cart')]");
    private By removeButtons = By.xpath("//span[contains(@class,'remove-item')] | //div[contains(text(),'Remove')] | //a[contains(text(),'Remove')]");

    public SnapdealPage(WebDriver driver) {
        this.driver = driver;
        this.validateHelper = new ValidateHelper(driver);
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    public void openPage() {
        driver.get(PAGE_URL);
        validateHelper.waitForPageLoaded();
    }

    public void searchProduct(String keyword) {
        try {
            WebElement box = wait.until(ExpectedConditions.visibilityOfElementLocated(searchBox));
            box.clear();
            box.sendKeys(keyword, Keys.ENTER);
            wait.until(ExpectedConditions.titleContains(keyword));
        } catch (Exception ignored) {
        }
    }

    public void selectFirstProduct() {
        originalWindow = driver.getWindowHandle();
        try {
            List<WebElement> products = wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(productItems));
            if (!products.isEmpty()) {
                products.get(0).click();
                Set<String> handles = driver.getWindowHandles();
                for (String handle : handles) {
                    if (!handle.equals(originalWindow)) {
                        driver.switchTo().window(handle);
                        break;
                    }
                }
            }
        } catch (Exception ignored) {
        }
    }

    public void addToCart() {
        try {
            ((JavascriptExecutor) driver).executeScript("window.scrollBy(0, 300);");
            WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(addToCartBtn));
            btn.click();
            Thread.sleep(2000);
        } catch (Exception ignored) {
        }
    }

    public void removeFromCart() {
        try {
            try {
                WebElement cart = driver.findElement(cartBtn);
                cart.click();
            } catch (Exception e) {
                driver.get("https://www.snapdeal.com/checkout");
            }

            List<WebElement> removes = driver.findElements(removeButtons);
            if (!removes.isEmpty()) {
                removes.get(0).click();
            }
        } catch (Exception ignored) {
        }
    }

    public String getPageTitle() {
        return driver.getTitle();
    }
}
