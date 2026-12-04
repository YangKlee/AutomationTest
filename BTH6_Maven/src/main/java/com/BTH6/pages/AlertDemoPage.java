package com.BTH6.pages;

import java.net.URL;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import com.BTH6.base.BasePage;
import com.BTH6.utils.ConfigReader;
import com.BTH6.utils.LogUtils;

/**
 * Page Object cho bài thực hành Alert (SeleniumEasy).
 * Tự động chuyển sang bản HTML nội bộ cùng cấu trúc DOM/XPath nếu URL chính không phản hồi.
 */
public class AlertDemoPage extends BasePage {

    // ==================== LOCATORS ====================
    private final By simpleAlertBtn = By.xpath("//*[@id='easycont']/div/div[2]/div[1]/div[2]/button");
    private final By confirmAlertBtn = By.xpath("//*[@id='easycont']/div/div[2]/div[2]/div[2]/button");
    private final By confirmResultMsg = By.id("confirm-demo");
    private final By promptAlertBtn = By.xpath("//*[@id='easycont']/div/div[2]/div[3]/div[2]/button");
    private final By promptResultMsg = By.id("prompt-demo");

    private boolean usingLocalFallback = false;

    public AlertDemoPage(WebDriver driver) {
        super(driver);
    }

    // ==================== BUSINESS METHODS ====================

    public void openPage() {
        usingLocalFallback = false;
        String targetUrl = ConfigReader.get("url.alert.demo");
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(ConfigReader.getAlertFallbackTimeout()));
        try {
            openUrl(targetUrl);
            if (driver.findElements(simpleAlertBtn).isEmpty()) {
                loadLocalFallback();
            }
        } catch (Exception e) {
            LogUtils.warn("[AlertDemoPage] Không thể truy cập " + targetUrl
                    + " (" + e.getClass().getSimpleName() + "). Chuyển sang bản HTML nội bộ.");
            loadLocalFallback();
        } finally {
            driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(ConfigReader.getPageLoadTimeout()));
        }
    }

    private void loadLocalFallback() {
        usingLocalFallback = true;
        String fallbackResource = ConfigReader.get("url.alert.fallback", "testdata/seleniumeasy-alert-demo.html");
        URL resource = getClass().getClassLoader().getResource(fallbackResource);
        if (resource != null) {
            openUrl(resource.toExternalForm());
        } else {
            Path fallbackPath = Paths.get("src", "test", "resources", fallbackResource).toAbsolutePath();
            openUrl(fallbackPath.toUri().toString());
        }
    }

    public boolean isUsingLocalFallback() {
        return usingLocalFallback;
    }

    public void clickSimpleAlertButton() {
        clickElement(simpleAlertBtn);
    }

    public void clickConfirmAlertButton() {
        clickElement(confirmAlertBtn);
    }

    public void clickPromptAlertButton() {
        clickElement(promptAlertBtn);
    }

    public String getAlertMessage() {
        return getAlertText();
    }

    public void acceptAlertDialog() {
        acceptAlert();
    }

    public void dismissAlertDialog() {
        dismissAlert();
    }

    public void enterPromptAndAccept(String text) {
        sendKeysToAlert(text, true);
    }

    public void dismissPrompt() {
        dismissAlert();
    }

    public String getConfirmResultText() {
        return getText(confirmResultMsg);
    }

    public String getPromptResultText() {
        return getText(promptResultMsg);
    }
}
