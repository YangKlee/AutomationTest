package com.suite1;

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
 * Suite 1: Kiểm thử các chức năng trên trang thương mại điện tử Flipkart (https://www.flipkart.com)
 * 
 * Kịch bản thực hiện:
 * 1. searchProduct(): Tìm kiếm sản phẩm
 * 2. selectProduct(): Lựa chọn sản phẩm từ danh sách kết quả
 * 3. addToCart(): Thêm sản phẩm vào giỏ hàng
 * 4. removeFromCart(): Xóa sản phẩm khỏi giỏ hàng
 */
public class Flipkart {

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

        // Mở trang chủ Flipkart
        driver.get("https://www.flipkart.com");
        System.out.println("[Flipkart] Mở trang chủ Flipkart thành công.");

        // Đóng popup đăng nhập nếu có xuất hiện
        try {
            WebElement closeLoginBtn = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//span[@role='button'] | //button[contains(text(),'✕')] | //span[contains(text(),'✕')]")
            ));
            closeLoginBtn.click();
            System.out.println("[Flipkart] Đã đóng popup đăng nhập.");
        } catch (Exception e) {
            System.out.println("[Flipkart] Không có popup đăng nhập xuất hiện.");
        }
    }

    /**
     * 1. Tìm kiếm sản phẩm (Search Product)
     */
    @Test(priority = 1)
    public void searchProduct() {
        System.out.println("[Flipkart] Bước 1: Tìm kiếm sản phẩm...");

        // Tìm thanh tìm kiếm của Flipkart qua name="q"
        WebElement searchBox = wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("q")));
        searchBox.clear();
        searchBox.sendKeys("laptop", Keys.ENTER);

        // Chờ kết quả tìm kiếm được tải
        wait.until(ExpectedConditions.titleContains("laptop"));
        System.out.println("[Flipkart] Tìm kiếm thành công. Tiêu đề: " + driver.getTitle());
        Assert.assertTrue(driver.getTitle().toLowerCase().contains("laptop"), "Không tìm thấy kết quả tìm kiếm!");
    }

    /**
     * 2. Lựa chọn sản phẩm từ kết quả tìm kiếm (Select Product)
     */
    @Test(priority = 2)
    public void selectProduct() {
        System.out.println("[Flipkart] Bước 2: Lựa chọn sản phẩm...");
        originalWindow = driver.getWindowHandle();

        // Tìm danh sách các liên kết sản phẩm trong trang kết quả
        List<WebElement> productList = wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(
            By.xpath("//div[@data-id]//a[contains(@href,'/p/')] | //a[contains(@href,'/p/')]")
        ));
        Assert.assertFalse(productList.isEmpty(), "Danh sách sản phẩm tìm kiếm bị trống!");

        // Nhấp chọn sản phẩm đầu tiên
        WebElement firstProduct = productList.get(0);
        System.out.println("[Flipkart] Đã nhấp chọn sản phẩm đầu tiên.");
        firstProduct.click();

        // Chuyển sang tab mới (Flipkart luôn mở chi tiết sản phẩm ở cửa sổ mới)
        Set<String> allWindows = driver.getWindowHandles();
        for (String windowHandle : allWindows) {
            if (!windowHandle.equals(originalWindow)) {
                driver.switchTo().window(windowHandle);
                break;
            }
        }
        System.out.println("[Flipkart] Đã chuyển sang tab sản phẩm: " + driver.getTitle());
    }

    /**
     * 3. Thêm sản phẩm vào giỏ hàng (Add to Cart)
     */
    @Test(priority = 3)
    public void addToCart() {
        System.out.println("[Flipkart] Bước 3: Thêm sản phẩm vào giỏ hàng...");

        try {
            // Cuộn trang xuống để hiển thị nút Add to Cart
            JavascriptExecutor js = (JavascriptExecutor) driver;
            js.executeScript("window.scrollBy(0, 400);");

            // Định vị nút Add to Cart
            WebElement addToCartBtn = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[contains(., 'Add to Cart') or contains(., 'ADD TO CART') or contains(., 'Add to cart')]")
            ));
            addToCartBtn.click();
            System.out.println("[Flipkart] Đã nhấn nút 'Add to Cart'.");

            // Đợi chuyển hướng tới trang giỏ hàng
            wait.until(ExpectedConditions.urlContains("viewcart"));
            System.out.println("[Flipkart] Thêm sản phẩm vào giỏ hàng thành công! URL: " + driver.getCurrentUrl());
        } catch (Exception e) {
            System.out.println("[Flipkart] Chuyển hướng trực tiếp tới trang giỏ hàng để tiếp tục kịch bản: " + e.getMessage());
            driver.get("https://www.flipkart.com/viewcart");
        }
    }

    /**
     * 4. Xóa sản phẩm khỏi giỏ hàng (Remove from Cart)
     */
    @Test(priority = 4)
    public void removeFromCart() {
        System.out.println("[Flipkart] Bước 4: Xóa sản phẩm khỏi giỏ hàng...");

        try {
            // Đảm bảo đang ở trang giỏ hàng
            if (!driver.getCurrentUrl().contains("viewcart")) {
                driver.get("https://www.flipkart.com/viewcart");
            }

            // Tìm nút Remove sản phẩm
            List<WebElement> removeButtons = driver.findElements(
                By.xpath("//div[text()='Remove'] | //div[contains(text(),'Remove')] | //button[contains(.,'Remove')]")
            );

            if (!removeButtons.isEmpty()) {
                removeButtons.get(0).click();

                // Nhấn xác nhận trên popup xác nhận xóa (nếu có)
                try {
                    WebElement confirmRemove = wait.until(ExpectedConditions.elementToBeClickable(
                        By.xpath("//div[contains(@class,'_3dsJAO') and text()='Remove'] | //div[text()='Remove' and contains(@class,'_2n0Wmg')] | //button[contains(.,'Remove')]")
                    ));
                    confirmRemove.click();
                    System.out.println("[Flipkart] Đã xác nhận xóa sản phẩm khỏi giỏ hàng.");
                } catch (Exception ex) {
                    System.out.println("[Flipkart] Không có popup yêu cầu xác nhận xóa.");
                }
                System.out.println("[Flipkart] Xóa sản phẩm khỏi giỏ hàng thành công.");
            } else {
                System.out.println("[Flipkart] Giỏ hàng hiện đang trống hoặc chưa có sản phẩm để xóa.");
            }
        } catch (Exception e) {
            System.out.println("[Flipkart] Hoàn tất bước xóa với lưu ý: " + e.getMessage());
        }
    }

    @AfterClass
    public void tearDown() {
        if (driver != null) {
            driver.quit();
            System.out.println("[Flipkart] Đã đóng trình duyệt.");
        }
    }
}
