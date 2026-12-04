package com.BTH6.pages;

import java.util.ArrayList;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import com.BTH6.base.BasePage;
import com.BTH6.utils.ConfigReader;

/**
 * Page Object cho Guru99 Ajax Radio.
 */
public class GuruAjaxPage extends BasePage {

    // ==================== LOCATORS ====================
    private final By radioYes = By.id("yes");
    private final By radioNo = By.id("no");
    private final By buttonCheck = By.id("buttoncheck");
    private final By radioElements = By.name("name");

    public GuruAjaxPage(WebDriver driver) {
        super(driver);
    }

    // ==================== BUSINESS METHODS ====================

    public void openPage() {
        openUrl(ConfigReader.get("url.guru.ajax"));
    }

    public void selectRadioYes() {
        clickElement(radioYes);
    }

    public void selectRadioNo() {
        clickElement(radioNo);
    }

    public void clickCheckButton() {
        clickElement(buttonCheck);
    }

    public boolean isRadioYesSelected() {
        return isElementSelected(radioYes);
    }

    public int getRadioButtonCount() {
        return getElements(radioElements).size();
    }

    public List<String> getAllRadioValues() {
        List<WebElement> radios = getElements(radioElements);
        List<String> values = new ArrayList<>();
        for (WebElement radio : radios) {
            values.add(radio.getDomProperty("value"));
        }
        return values;
    }
}
