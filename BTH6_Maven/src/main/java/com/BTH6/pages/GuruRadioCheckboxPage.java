package com.BTH6.pages;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import com.BTH6.base.ValidateHelper;

/**
 * POM cho Guru99 Radio & Checkbox - dùng Actions class để click thay cho WebElement.click()
 */
public class GuruRadioCheckboxPage {

    private final WebDriver driver;
    private final ValidateHelper validateHelper;

    public static final String PAGE_URL = "https://demo.guru99.com/test/radio.html";

    private final By radioButtons = By.cssSelector("input[type='radio']");
    private final By checkboxes = By.cssSelector("input[type='checkbox']");

    public GuruRadioCheckboxPage(WebDriver driver) {
        this.driver = driver;
        this.validateHelper = new ValidateHelper(driver);
    }

    public void openPage() {
        driver.get(PAGE_URL);
        validateHelper.waitForPageLoaded();
    }

    public void selectRadio(int index) {
        List<WebElement> radios = validateHelper.getElements(radioButtons);
        if (index >= 0 && index < radios.size()) {
            validateHelper.clickElement(radios.get(index));
        }
    }

    public boolean isRadioSelected(int index) {
        List<WebElement> radios = validateHelper.getElements(radioButtons);
        if (index >= 0 && index < radios.size()) {
            return radios.get(index).isSelected();
        }
        return false;
    }

    public void setCheckbox(int index, boolean checked) {
        List<WebElement> boxes = validateHelper.getElements(checkboxes);
        if (index >= 0 && index < boxes.size()) {
            WebElement box = boxes.get(index);
            if (box.isSelected() != checked) {
                validateHelper.clickElement(box);
            }
        }
    }

    public boolean isCheckboxSelected(int index) {
        List<WebElement> boxes = validateHelper.getElements(checkboxes);
        if (index >= 0 && index < boxes.size()) {
            return boxes.get(index).isSelected();
        }
        return false;
    }

    public int getRadioCount() {
        return validateHelper.getElements(radioButtons).size();
    }

    public int getCheckboxCount() {
        return validateHelper.getElements(checkboxes).size();
    }
}
