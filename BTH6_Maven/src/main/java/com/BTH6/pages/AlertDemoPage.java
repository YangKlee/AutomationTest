package com.BTH6.pages;

import java.net.URL;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import com.BTH6.base.ValidateHelper;

/**
 * POM cho bài thực hành Alert sử dụng http://demo.seleniumeasy.com/javascript-alert-box-demo.html
 * (Tự động dùng bản HTML nội bộ cùng cấu trúc DOM/XPath nếu trang demo.seleniumeasy.com không phản hồi).
 */
public class AlertDemoPage {

    private final WebDriver driver;
    private final ValidateHelper validateHelper;

    public static final String PAGE_URL = "http://demo.seleniumeasy.com/javascript-alert-box-demo.html";

    // Exact SeleniumEasy locators
    private final By simpleAlertBtn = By.xpath("//*[@id='easycont']/div/div[2]/div[1]/div[2]/button");
    private final By confirmAlertBtn = By.xpath("//*[@id='easycont']/div/div[2]/div[2]/div[2]/button");
    private final By confirmResultMsg = By.id("confirm-demo");
    private final By promptAlertBtn = By.xpath("//*[@id='easycont']/div/div[2]/div[3]/div[2]/button");
    private final By promptResultMsg = By.id("prompt-demo");

    private boolean usingLocalFallback = false;

    public AlertDemoPage(WebDriver driver) {
        this.driver = driver;
        this.validateHelper = new ValidateHelper(driver);
    }

    public void openPage() {
        usingLocalFallback = false;
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(10));
        try {
            driver.get(PAGE_URL);
            validateHelper.waitForPageLoaded();
            if (driver.findElements(simpleAlertBtn).isEmpty()) {
                loadLocalFallback();
            }
        } catch (Exception e) {
            System.out.println("[AlertDemoPage] Không thể truy cập " + PAGE_URL
                    + " (" + e.getClass().getSimpleName() + "). Chuyển sang bản HTML nội bộ cùng cấu trúc.");
            loadLocalFallback();
        } finally {
            driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(60));
        }
    }

    private void loadLocalFallback() {
        usingLocalFallback = true;
        URL resource = getClass().getClassLoader().getResource("seleniumeasy-alert-demo.html");
        if (resource != null) {
            driver.get(resource.toExternalForm());
        } else {
            Path fallbackPath = Paths.get("src", "test", "resources", "seleniumeasy-alert-demo.html").toAbsolutePath();
            driver.get(fallbackPath.toUri().toString());
        }
        validateHelper.waitForPageLoaded();
    }

    public boolean isUsingLocalFallback() {
        return usingLocalFallback;
    }

    public void clickSimpleAlertButton() {
        validateHelper.clickElement(simpleAlertBtn);
    }

    public void clickConfirmAlertButton() {
        validateHelper.clickElement(confirmAlertBtn);
    }

    public void clickPromptAlertButton() {
        validateHelper.clickElement(promptAlertBtn);
    }

    public String getAlertMessage() {
        return validateHelper.getAlertText();
    }

    public void acceptAlert() {
        validateHelper.acceptAlert();
    }

    public void dismissAlert() {
        validateHelper.dismissAlert();
    }

    public void enterPromptAndAccept(String text) {
        validateHelper.sendKeysToAlert(text, true);
    }

    public void dismissPrompt() {
        validateHelper.dismissAlert();
    }

    public String getConfirmResultText() {
        return validateHelper.getText(confirmResultMsg);
    }

    public String getPromptResultText() {
        return validateHelper.getText(promptResultMsg);
    }
}
