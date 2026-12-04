package com.bth4.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import com.bth4.base.BasePage;
import com.bth4.utils.ConfigReader;

/**
 * Page Object for Guru99 Radio & Checkbox Demo (https://demo.guru99.com/test/radio.html).
 */
public class GuruRadioCheckboxPage extends BasePage {

    private final By radioOption1 = By.id("vfb-7-1");
    private final By radioOption2 = By.id("vfb-7-2");
    private final By radioOption3 = By.id("vfb-7-3");
    private final By checkbox1 = By.id("vfb-6-0");
    private final By checkbox2 = By.id("vfb-6-1");
    private final By checkbox3 = By.id("vfb-6-2");

    public GuruRadioCheckboxPage(WebDriver driver) {
        super(driver);
    }

    public GuruRadioCheckboxPage open() {
        openUrl(ConfigReader.get("url.guru.radio"));
        waitForClickable(radioOption1);
        return this;
    }

    public GuruRadioCheckboxPage selectRadioOption1() {
        click(radioOption1);
        return this;
    }

    public GuruRadioCheckboxPage selectRadioOption2() {
        click(radioOption2);
        return this;
    }

    public GuruRadioCheckboxPage selectRadioOption3() {
        click(radioOption3);
        return this;
    }

    public boolean isRadioOption1Selected() {
        return isSelected(radioOption1);
    }

    public boolean isRadioOption2Selected() {
        return isSelected(radioOption2);
    }

    public boolean isRadioOption3Selected() {
        return isSelected(radioOption3);
    }

    public GuruRadioCheckboxPage toggleCheckbox1() {
        click(checkbox1);
        return this;
    }

    public GuruRadioCheckboxPage toggleCheckbox2() {
        click(checkbox2);
        return this;
    }

    public GuruRadioCheckboxPage toggleCheckbox3() {
        click(checkbox3);
        return this;
    }

    public boolean isCheckbox1Selected() {
        return isSelected(checkbox1);
    }

    public boolean isCheckbox2Selected() {
        return isSelected(checkbox2);
    }

    public boolean isCheckbox3Selected() {
        return isSelected(checkbox3);
    }
}
