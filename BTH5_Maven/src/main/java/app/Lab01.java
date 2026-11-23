package app;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.Test;

import Driver.WebDriverFactory;

/**
 * Lab 1: Priority test trong TestNG
 * 
 * Mục đích:
 * Mặc định TestNG thực thi các phương thức @Test theo thứ tự bảng chữ cái (A-Z).
 * Nếu không thiết lập thứ tự, TestNG sẽ chạy theo thứ tự:
 *   FaceBookPageTitleVerification() -> launchGoogle() -> openBrowser() -> performSearchAndClick1stLink()
 * Khi đó, các phương thức kiểm thử sẽ bị lỗi (NullPointerException) vì trình duyệt chưa được khởi tạo.
 * 
 * Sử dụng thuộc tính 'priority' để quy định thứ tự chạy đúng theo kịch bản:
 *   Method 1 (priority = 1): openBrowser() -> Mở trình duyệt Chrome/Firefox
 *   Method 2 (priority = 2): launchGoogle() -> Truy cập vào Google.com
 *   Method 3 (priority = 3): performSearchAndClick1stLink() -> Tìm kiếm với từ khóa "Facebook"
 *   Method 4 (priority = 4): FaceBookPageTitleVerification() -> Xác minh tiêu đề trang tìm kiếm
 */
public class Lab01 {

    // Khởi tạo đối tượng WebDriver dùng chung xuyên suốt các test method
    private WebDriver driver;

    /**
     * Method 1: Mở trình duyệt (openBrowser)
     * Ưu tiên chạy đầu tiên (priority = 1)
     */
    @Test(priority = 1)
    public void openBrowser() {
        // Sử dụng WebDriverFactory có sẵn trong package Driver
        driver = WebDriverFactory.getChromeDriver();

        // Tối đa hóa cửa sổ trình duyệt
        driver.manage().window().maximize();

        // Thiết lập thời gian chờ ngầm định 10 giây
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));

        System.out.println("Method 1: Mở trình duyệt Chrome thành công.");
    }

    /**
     * Method 2: Điều hướng tới trang chủ Google.com (launchGoogle)
     * Ưu tiên chạy thứ hai (priority = 2)
     */
    @Test(priority = 2)
    public void launchGoogle() {
        // Truy cập vào Google.com
        driver.get("https://www.google.com");

        System.out.println("Method 2: Đã truy cập Google.com.");
    }

    /**
     * Method 3: Thực hiện tìm kiếm từ khóa "Facebook" (performSearchAndClick1stLink)
     * Ưu tiên chạy thứ ba (priority = 3)
     */
    @Test(priority = 3)
    public void performSearchAndClick1stLink() {
        // Tìm ô nhập từ khóa tìm kiếm của Google qua thuộc tính name="q"
        WebElement searchBox = driver.findElement(By.name("q"));

        // Nhập từ khóa "Facebook" và nhấn ENTER để tìm kiếm
        searchBox.sendKeys("Facebook", Keys.ENTER);

        System.out.println("Method 3: Đã thực hiện tìm kiếm với từ khóa 'Facebook'.");
    }

    /**
     * Method 4: Xác minh tiêu đề trang tìm kiếm (FaceBookPageTitleVerification)
     * Ưu tiên chạy cuối cùng (priority = 4)
     */
    @Test(priority = 4)
    public void FaceBookPageTitleVerification() {
        // Chờ tiêu đề trang chứa từ khóa "Facebook"
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        wait.until(ExpectedConditions.titleContains("Facebook"));

        // Lấy tiêu đề hiện tại của trình duyệt
        String actualTitle = driver.getTitle();
        System.out.println("Method 4: Tiêu đề trang thực tế nhận được là: " + actualTitle);

        // Xác minh tiêu đề:
        // Kiểm tra tiêu đề trang có chứa từ khóa "Facebook"
        Assert.assertTrue(actualTitle.contains("Facebook"), 
            "Tiêu đề trang không chứa từ khóa 'Facebook'! Tiêu đề thực tế: " + actualTitle);

        // Kiểm tra tiêu đề có liên quan tới trang tìm kiếm Google
        // (Bao gồm "Google Search", "Tìm trên Google", "Google" hoặc URL tìm kiếm của Google)
        boolean isGoogleSearch = actualTitle.contains("Google Search") 
                || actualTitle.contains("Tìm trên Google")
                || actualTitle.contains("Google") 
                || actualTitle.toLowerCase().contains("google.com/search");

        Assert.assertTrue(isGoogleSearch, 
            "Trang hiện tại không phải trang tìm kiếm Google! Tiêu đề thực tế: " + actualTitle);

        System.out.println("Xác minh tiêu đề Google search thành công!");
    }

    /**
     * Dọn dẹp và đóng trình duyệt sau khi hoàn thành tất cả các test
     */
    @AfterClass
    public void tearDown() {
        if (driver != null) {
            driver.quit();
            System.out.println("Đã đóng trình duyệt.");
        }
    }
}
