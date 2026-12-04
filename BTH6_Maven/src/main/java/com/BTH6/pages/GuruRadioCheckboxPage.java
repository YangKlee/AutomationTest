package com.BTH6.pages;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import com.BTH6.base.BasePage;
import com.BTH6.utils.ConfigReader;

/**
 * Page Object cho Guru99 Radio & Checkbox.
 */
public class GuruRadioCheckboxPage extends BasePage {

    // ==================== LOCATORS ====================
    private final By radioButtons = By.cssSelector("input[type='radio']");
    private final By checkboxes = By.cssSelector("input[type='checkbox']");

    public GuruRadioCheckboxPage(WebDriver driver) {
        super(driver);
    }

    // ==================== BUSINESS METHODS ====================

    public void openPage() {
        openUrl(ConfigReader.get("url.guru.radio"));
    }

    public void selectRadio(int index) {
        List<WebElement> radios = getElements(radioButtons);
        if (index >= 0 && index < radios.size()) {
            clickElement(radios.get(index));
        }
    }

    public boolean isRadioSelected(int index) {
        List<WebElement> radios = getElements(radioButtons);
        if (index >= 0 && index < radios.size()) {
            return radios.get(index).isSelected();
        }
        return false;
    }

    public void setCheckbox(int index, boolean checked) {
        List<WebElement> boxes = getElements(checkboxes);
        if (index >= 0 && index < boxes.size()) {
            WebElement box = boxes.get(index);
            if (box.isSelected() != checked) {
                clickElement(box);
            }
        }
    }

    public boolean isCheckboxSelected(int index) {
        List<WebElement> boxes = getElements(checkboxes);
        if (index >= 0 && index < boxes.size()) {
            return boxes.get(index).isSelected();
        }
        return false;
    }

    public int getRadioCount() {
        return getElements(radioButtons).size();
    }

    public int getCheckboxCount() {
        return getElements(checkboxes).size();
    }
}
