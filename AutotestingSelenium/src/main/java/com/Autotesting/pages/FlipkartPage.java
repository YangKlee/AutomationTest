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

public class FlipkartPage {

    private WebDriver driver;
    private ValidateHelper validateHelper;
    private WebDriverWait wait;
    private String originalWindow;

    public static final String PAGE_URL = "https://www.flipkart.com";

    private By closeLoginBtn = By.xpath("//span[@role='button'] | //button[contains(text(),'✕')] | //span[contains(text(),'✕')]");
    private By searchBox = By.name("q");
    private By productLinks = By.xpath("//div[@data-id]//a[contains(@href,'/p/')] | //a[contains(@href,'/p/')]");
    private By addToCartBtn = By.xpath("//button[contains(., 'Add to Cart') or contains(., 'ADD TO CART') or contains(., 'Add to cart')]");
    private By removeButtons = By.xpath("//div[text()='Remove'] | //div[contains(text(),'Remove')] | //button[contains(.,'Remove')]");
    private By confirmRemove = By.xpath("//div[contains(@class,'_3dsJAO') and text()='Remove'] | //div[text()='Remove' and contains(@class,'_2n0Wmg')] | //button[contains(.,'Remove')]");

    public FlipkartPage(WebDriver driver) {
        this.driver = driver;
        this.validateHelper = new ValidateHelper(driver);
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    public void openPage() {
        driver.get(PAGE_URL);
        closePopupIfPresent();
    }

    public void closePopupIfPresent() {
        try {
            WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(closeLoginBtn));
            btn.click();
        } catch (Exception ignored) {
        }
    }

    public void searchProduct(String keyword) {
        WebElement box = wait.until(ExpectedConditions.visibilityOfElementLocated(searchBox));
        box.clear();
        box.sendKeys(keyword, Keys.ENTER);
        wait.until(ExpectedConditions.titleContains(keyword));
    }

    public void selectFirstProduct() {
        originalWindow = driver.getWindowHandle();
        List<WebElement> products = wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(productLinks));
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
    }

    public void addToCart() {
        try {
            ((JavascriptExecutor) driver).executeScript("window.scrollBy(0, 400);");
            WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(addToCartBtn));
            btn.click();
            wait.until(ExpectedConditions.urlContains("viewcart"));
        } catch (Exception e) {
            driver.get("https://www.flipkart.com/viewcart");
        }
    }

    public void removeFromCart() {
        try {
            if (!driver.getCurrentUrl().contains("viewcart")) {
                driver.get("https://www.flipkart.com/viewcart");
            }
            List<WebElement> removes = driver.findElements(removeButtons);
            if (!removes.isEmpty()) {
                removes.get(0).click();
                try {
                    WebElement confirm = wait.until(ExpectedConditions.elementToBeClickable(confirmRemove));
                    confirm.click();
                } catch (Exception ignored) {
                }
            }
        } catch (Exception ignored) {
        }
    }

    public String getPageTitle() {
        return driver.getTitle();
    }
}
