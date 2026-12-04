package com.BTH3.pages;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import com.BTH3.base.BasePage;
import com.BTH3.utils.ConfigReader;

/**
 * Page Object cho trang demo Radio button và Checkbox của Guru99.
 */
public class GuruRadioCheckboxPage extends BasePage {

    // Locators
    private static final By RADIO_INPUTS = By.cssSelector("input[type='radio']");
    private static final By CHECKBOX_INPUTS = By.cssSelector("input[type='checkbox']");

    public GuruRadioCheckboxPage(WebDriver driver) {
        super(driver);
    }

    // Business Actions
    public GuruRadioCheckboxPage open() {
        openUrl(ConfigReader.getUrl("url.guru99.radio"));
        waitForCountMoreThan(RADIO_INPUTS, 1);
        return this;
    }

    public int getRadioCount() {
        return findElements(RADIO_INPUTS).size();
    }

    public GuruRadioCheckboxPage selectRadioAt(int index) {
        List<WebElement> radios = findElements(RADIO_INPUTS);
        click(radios.get(index));
        return this;
    }

    public boolean isRadioSelected(int index) {
        return findElements(RADIO_INPUTS).get(index).isSelected();
    }

    public boolean areOtherRadiosDeselected(int selectedIndex) {
        List<WebElement> radios = findElements(RADIO_INPUTS);
        for (int i = 0; i < radios.size(); i++) {
            boolean expected = (i == selectedIndex);
            if (radios.get(i).isSelected() != expected) {
                return false;
            }
        }
        return true;
    }

    public int getCheckboxCount() {
        return findElements(CHECKBOX_INPUTS).size();
    }

    public GuruRadioCheckboxPage setCheckboxAt(int index, boolean checked) {
        List<WebElement> boxes = findElements(CHECKBOX_INPUTS);
        setChecked(boxes.get(index), checked);
        return this;
    }

    public GuruRadioCheckboxPage setAllCheckboxes(boolean checked) {
        List<WebElement> boxes = findElements(CHECKBOX_INPUTS);
        for (WebElement box : boxes) {
            setChecked(box, checked);
        }
        return this;
    }

    public boolean isCheckboxSelected(int index) {
        return findElements(CHECKBOX_INPUTS).get(index).isSelected();
    }
}
