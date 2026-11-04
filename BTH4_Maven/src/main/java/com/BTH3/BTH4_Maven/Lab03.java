package com.BTH3.BTH4_Maven;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.PageLoadStrategy;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriverException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

public class Lab03 {

    // Chay main de click thu va xem trang thai tren Console.
    public static void main(String[] args) throws InterruptedException {
        ChromeOptions options = new ChromeOptions();
        // Khong cho tai het tai nguyen; danh 30 giay de nguoi dung check robot.
        options.setPageLoadStrategy(PageLoadStrategy.NONE);
        WebDriver driver = new ChromeDriver(options);
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        try {
            driver.manage().window().maximize();
            driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(45));
            radioVaCheckbox(driver, wait);
            facebookCheckbox(driver, wait);
            dropdownQuocGia(driver, wait);

            // Van tiep tuc minh hoa neu website ben ngoai khong truy cap duoc.
            try {
                dropdownNhieuLuaChon(driver, wait);
            } catch (WebDriverException e) {
                System.out.println("Khong thao tac duoc JSBin (co the bi Cloudflare chan): "
                        + e.getMessage());
            }
            try {
                dropdownTrizen(driver, wait);
            } catch (WebDriverException e) {
                System.out.println("Khong thao tac duoc Trizen: " + e.getMessage());
            }
            Thread.sleep(2000);
        } finally {
            driver.quit();
        }
    }

    private static void radioVaCheckbox(WebDriver driver, WebDriverWait wait)
            throws InterruptedException {
        moTrangVaCho(driver, "https://demo.guru99.com/test/radio.html");
        WebElement radio1 = wait.until(ExpectedConditions.elementToBeClickable(By.id("vfb-7-1")));
        WebElement radio2 = driver.findElement(By.id("vfb-7-2"));
        radio1.click();
        System.out.println("Radio Option 1 selected: " + radio1.isSelected());
        Thread.sleep(1000);
        radio2.click();
        System.out.println("Radio Option 2 selected: " + radio2.isSelected());
        System.out.println("Radio Option 1 sau khi chon Option 2: " + radio1.isSelected());
        Thread.sleep(1000);

        WebElement checkbox1 = driver.findElement(By.id("vfb-6-0"));
        WebElement checkbox3 = driver.findElement(By.id("vfb-6-2"));
        checkbox1.click();
        System.out.println("Checkbox 1: " + checkbox1.isSelected());
        Thread.sleep(1000);
        checkbox3.click();
        System.out.println("Checkbox 3: " + checkbox3.isSelected());
        Thread.sleep(1000);
        // Click lan nua de bo chon checkbox.
        checkbox1.click();
        System.out.println("Checkbox 1 sau khi click lai: " + checkbox1.isSelected());
        System.out.println("Checkbox 3 van duoc chon: " + checkbox3.isSelected());
        Thread.sleep(1000);
    }

    private static void facebookCheckbox(WebDriver driver, WebDriverWait wait)
            throws InterruptedException {
        moTrangVaCho(driver, "https://demo.guru99.com/test/facebook.html");
        WebElement remember = wait.until(ExpectedConditions.elementToBeClickable(By.id("persist_box")));
        for (int i = 0; i < 2; i++) {
            remember.click();
            System.out.println("Facebook Keep me logged in: " + remember.isSelected());
            Thread.sleep(1000);
        }
    }

    private static void dropdownQuocGia(WebDriver driver, WebDriverWait wait)
            throws InterruptedException {
        moTrangVaCho(driver, "https://demo.guru99.com/test/newtours/register.php");
        Select country = new Select(wait.until(
                ExpectedConditions.elementToBeClickable(By.name("country"))));
        country.selectByVisibleText("ANTARCTICA");
        System.out.println("Chon theo text: " + country.getFirstSelectedOption().getText());
        Thread.sleep(1000);
        country.selectByValue("ALBANIA");
        System.out.println("Chon theo value: " + country.getFirstSelectedOption().getText());
        Thread.sleep(1000);
        country.selectByIndex(1); // Vi tri bat dau tu 0.
        System.out.println("Chon theo index: " + country.getFirstSelectedOption().getText());
        Thread.sleep(1000);
    }

    private static void dropdownNhieuLuaChon(WebDriver driver, WebDriverWait wait)
            throws InterruptedException {
        moTrangVaCho(driver, "http://jsbin.com/osebed/2");
        Select fruits = new Select(wait.until(
                ExpectedConditions.elementToBeClickable(By.id("fruits"))));
        System.out.println("Dropdown cho phep chon nhieu: " + fruits.isMultiple());
        fruits.selectByVisibleText("Banana");
        Thread.sleep(1000);
        fruits.selectByIndex(1);
        Thread.sleep(1000);
        for (WebElement option : fruits.getAllSelectedOptions()) {
            System.out.println("Trai cay dang chon: " + option.getText());
        }
        if (fruits.isMultiple()) {
            fruits.deselectByVisibleText("Banana");
            System.out.println("Da bo chon Banana");
            Thread.sleep(1000);
            fruits.deselectAll();
            System.out.println("So lua chon sau deselectAll: " + fruits.getAllSelectedOptions().size());
            Thread.sleep(1000);
        }
    }

    // Mo trang truoc de nguoi dung co the xac minh robot thu cong trong 30 giay.
    private static void moTrangVaCho(WebDriver driver, String url) throws InterruptedException {
        System.out.println("Dang mo: " + url);
        try {
            driver.get(url);
        } catch (TimeoutException e) {
            // Neu dieu huong van timeout, giu trinh duyet de nguoi dung xu ly thu cong.
            System.out.println("Mo trang bi timeout, ban kiem tra trang tren trinh duyet.");
        }
        System.out.println("Cho 30 giay de ban check robot thu cong...");
        Thread.sleep(30000);
        System.out.println("Het 30 giay, tiep tuc thao tac.");
    }

    private static void dropdownTrizen(WebDriver driver, WebDriverWait wait)
            throws InterruptedException {
        moTrangVaCho(driver, System.getProperty("lab03.trizen.url",
                "https://techydevs.com/demos/themes/html/trizen-demo/trizen/index.html"));
        if (driver.getTitle().contains("404")
                || driver.findElement(By.tagName("body")).getText().contains("That page isn’t here")) {
            System.out.println("Link Trizen hien tra ve trang 404, khong co dropdown de click.");
            return;
        }
        // Bootstrap Select: click nut mo menu, sau do click lua chon.
        WebElement dropdown = wait.until(d -> {
            for (WebElement element : d.findElements(By.cssSelector(".bootstrap-select"))) {
                if (element.isDisplayed()) {
                    return element;
                }
            }
            return null;
        });
        dropdown.findElement(By.cssSelector("button.dropdown-toggle")).click();
        Thread.sleep(1000);
        WebElement option = wait.until(d -> {
            for (WebElement element : dropdown.findElements(
                    By.cssSelector(".dropdown-menu li:not(.disabled):not(.selected) a"))) {
                if (element.isDisplayed() && element.isEnabled() && !element.getText().trim().isEmpty()) {
                    return element;
                }
            }
            return null;
        });
        System.out.println("Click lua chon Trizen: " + option.getText());
        option.click();
        Thread.sleep(1000);
        System.out.println("Dropdown Trizen dang hien thi: "
                + dropdown.findElement(By.cssSelector("button.dropdown-toggle")).getText());
    }
}
