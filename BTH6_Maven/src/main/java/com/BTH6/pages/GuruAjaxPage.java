package com.BTH6.pages;

import java.util.ArrayList;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import com.BTH6.base.ValidateHelper;

/**
 * POM cho Guru99 Ajax Radio - dùng Actions class để click thay cho WebElement.click()
 */
public class GuruAjaxPage {

    private final WebDriver driver;
    private final ValidateHelper validateHelper;

    public static final String PAGE_URL = "http://demo.guru99.com/test/ajax.html";

    private final By radioYes = By.id("yes");
    private final By radioNo = By.id("no");
    private final By buttonCheck = By.id("buttoncheck");
    private final By radioElements = By.name("name");

    public GuruAjaxPage(WebDriver driver) {
        this.driver = driver;
        this.validateHelper = new ValidateHelper(driver);
    }

    public void openPage() {
        driver.get(PAGE_URL);
        validateHelper.waitForPageLoaded();
    }

    public void selectRadioYes() {
        validateHelper.clickElement(radioYes);
    }

    public void selectRadioNo() {
        validateHelper.clickElement(radioNo);
    }

    public void clickCheckButton() {
        validateHelper.clickElement(buttonCheck);
    }

    public boolean isRadioYesSelected() {
        return driver.findElement(radioYes).isSelected();
    }

    public List<WebElement> getAllRadioButtons() {
        return validateHelper.getElements(radioElements);
    }

    public List<String> getAllRadioValues() {
        List<WebElement> radios = getAllRadioButtons();
        List<String> values = new ArrayList<>();
        for (WebElement radio : radios) {
            values.add(radio.getDomProperty("value"));
        }
        return values;
    }
}
