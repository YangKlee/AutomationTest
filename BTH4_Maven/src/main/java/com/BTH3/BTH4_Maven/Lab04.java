package com.BTH3.BTH4_Maven;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.PageLoadStrategy;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.Test;

public class Lab04 {

    // Eclipse: Run As > TestNG Test.
    @Test
    public void verifyHomepageTitle() {
        String baseUrl = "https://opensource-demo.orangehrmlive.com/";
        String expectedTitle = "OrangeHRM";

        ChromeOptions options = new ChromeOptions();
        options.setPageLoadStrategy(PageLoadStrategy.EAGER);
        WebDriver driver = new ChromeDriver(options);

        try {
            driver.manage().window().maximize();
            driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(60));
            driver.get(baseUrl);

            // Cho trang dang nhap hien thi truoc khi doc tieu de.
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(30));
            wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("username")));

            String actualTitle = driver.getTitle();
            System.out.println("Expected title: " + expectedTitle);
            System.out.println("Actual title: " + actualTitle);
            Assert.assertEquals(actualTitle, expectedTitle, "Tieu de website khong dung");
        } finally {
            driver.quit();
        }
    }


}
