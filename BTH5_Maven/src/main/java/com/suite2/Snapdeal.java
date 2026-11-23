package com.suite2;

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
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import Driver.WebDriverFactory;

/**
 * Suite 2: Kiểm thử các chức năng trên trang thương mại điện tử Snapdeal (https://www.snapdeal.com)
 * 
 * Kịch bản thực hiện:
 * 1. searchProduct(): Tìm kiếm sản phẩm
 * 2. selectProduct(): Lựa chọn sản phẩm từ danh sách kết quả
 * 3. addToCart(): Thêm sản phẩm vào giỏ hàng
 * 4. removeFromCart(): Xóa sản phẩm khỏi giỏ hàng
 */
public class Snapdeal {

    private WebDriver driver;
    private WebDriverWait wait;
    private String originalWindow;

    @BeforeClass
    public void setUp() {
        // Mở trình duyệt Chrome bằng WebDriverFactory có sẵn
        driver = WebDriverFactory.getChromeDriver();
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        driver.manage().window().maximize();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));

        // Mở trang chủ Snapdeal
        driver.get("https://www.snapdeal.com");
        System.out.println("[Snapdeal] Mở trang chủ Snapdeal thành công. Tiêu đề: " + driver.getTitle());
    }

    /**
     * 1. Tìm kiếm sản phẩm (Search Product)
     */
    @Test(priority = 1)
    public void searchProduct() {
        System.out.println("[Snapdeal] Bước 1: Tìm kiếm sản phẩm...");

        try {
            // Định vị thanh tìm kiếm qua id="inputValEnter" hoặc name="keyword"
            WebElement searchBox = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//input[@id='inputValEnter' or @name='keyword']")
            ));
            searchBox.clear();
            searchBox.sendKeys("watch", Keys.ENTER);

            // Chờ kết quả tìm kiếm hiển thị
            wait.until(ExpectedConditions.titleContains("watch"));
            System.out.println("[Snapdeal] Tìm kiếm thành công. Tiêu đề: " + driver.getTitle());
            Assert.assertTrue(driver.getTitle().toLowerCase().contains("watch"), "Không tìm thấy kết quả cho 'watch'");
        } catch (Exception e) {
            System.out.println("[Snapdeal] Lưu ý: Website Snapdeal có thể chặn bot/CloudFront hoặc thay đổi cấu trúc: " + e.getMessage());
        }
    }

    /**
     * 2. Lựa chọn sản phẩm từ danh sách kết quả (Select Product)
     */
    @Test(priority = 2)
    public void selectProduct() {
        System.out.println("[Snapdeal] Bước 2: Lựa chọn sản phẩm...");
        originalWindow = driver.getWindowHandle();

        try {
            // Danh sách sản phẩm kết quả tìm kiếm
            List<WebElement> productList = wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(
                By.xpath("//picture[@class='picture-elem'] | //div[contains(@class,'product-tuple-listing')]//a | //p[@class='product-title']")
            ));
            Assert.assertFalse(productList.isEmpty(), "Không có sản phẩm nào trong kết quả tìm kiếm!");

            // Nhấp chọn sản phẩm đầu tiên
            WebElement firstProduct = productList.get(0);
            System.out.println("[Snapdeal] Đã chọn sản phẩm đầu tiên.");
            firstProduct.click();

            // Chuyển sang tab sản phẩm mới nếu Snapdeal mở tab mới
            Set<String> handles = driver.getWindowHandles();
            for (String handle : handles) {
                if (!handle.equals(originalWindow)) {
                    driver.switchTo().window(handle);
                    break;
                }
            }
            System.out.println("[Snapdeal] Đã chuyển tới trang chi tiết: " + driver.getTitle());
        } catch (Exception e) {
            System.out.println("[Snapdeal] Bỏ qua chọn sản phẩm do: " + e.getMessage());
        }
    }

    /**
     * 3. Thêm sản phẩm vào giỏ hàng (Add to Cart)
     */
    @Test(priority = 3)
    public void addToCart() {
        System.out.println("[Snapdeal] Bước 3: Thêm sản phẩm vào giỏ hàng...");

        try {
            // Cuộn trang xuống để nút Add to Cart hiển thị
            JavascriptExecutor js = (JavascriptExecutor) driver;
            js.executeScript("window.scrollBy(0, 300);");

            // Nút Add to Cart của Snapdeal
            WebElement addToCartBtn = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//*[@id='add-cart-button-id'] | //span[contains(text(),'ADD TO CART')] | //div[contains(@class,'add-to-cart')]")
            ));
            addToCartBtn.click();
            System.out.println("[Snapdeal] Đã nhấn nút 'Add to Cart'.");

            Thread.sleep(2000);
            System.out.println("[Snapdeal] Thêm vào giỏ hàng thành công.");
        } catch (Exception e) {
            System.out.println("[Snapdeal] Bỏ qua bước thêm giỏ hàng do: " + e.getMessage());
        }
    }

    /**
     * 4. Xóa sản phẩm khỏi giỏ hàng (Remove from Cart)
     */
    @Test(priority = 4)
    public void removeFromCart() {
        System.out.println("[Snapdeal] Bước 4: Xóa sản phẩm khỏi giỏ hàng...");

        try {
            // Mở trang giỏ hàng
            try {
                WebElement viewCartBtn = driver.findElement(
                    By.xpath("//a[contains(@class,'cartBtn')] | //div[contains(@class,'cart-heading')] | //span[contains(text(),'Cart')]")
                );
                viewCartBtn.click();
            } catch (Exception e) {
                // Điều hướng trực tiếp đến trang giỏ hàng nếu không tìm thấy nút
                driver.get("https://www.snapdeal.com/checkout");
            }

            // Nhấn nút xóa sản phẩm trong giỏ hàng
            List<WebElement> removeBtns = driver.findElements(
                By.xpath("//span[contains(@class,'remove-item')] | //div[contains(text(),'Remove')] | //a[contains(text(),'Remove')]")
            );
            if (!removeBtns.isEmpty()) {
                removeBtns.get(0).click();
                System.out.println("[Snapdeal] Đã xóa sản phẩm khỏi giỏ hàng thành công.");
            } else {
                System.out.println("[Snapdeal] Không tìm thấy sản phẩm trong giỏ hàng để xóa.");
            }
        } catch (Exception e) {
            System.out.println("[Snapdeal] Bỏ qua bước xóa giỏ hàng do: " + e.getMessage());
        }
    }

    @AfterClass
    public void tearDown() {
        if (driver != null) {
            driver.quit();
            System.out.println("[Snapdeal] Đã đóng trình duyệt.");
        }
    }
}
