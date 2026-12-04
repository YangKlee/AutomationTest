package com.bth4.pages;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import com.bth4.base.BasePage;
import com.bth4.utils.ConfigReader;

/**
 * Page Object for Guru99 NewTours Registration Page (country dropdown).
 */
public class GuruNewToursRegisterPage extends BasePage {

    private final By countryDropdown = By.name("country");

    public GuruNewToursRegisterPage(WebDriver driver) {
        super(driver);
    }

    public GuruNewToursRegisterPage open() {
        openUrl(ConfigReader.get("url.guru.newtours.register"));
        waitForClickable(countryDropdown);
        return this;
    }

    public GuruNewToursRegisterPage selectCountryByVisibleText(String countryText) {
        selectByVisibleText(countryDropdown, countryText);
        return this;
    }

    public GuruNewToursRegisterPage selectCountryByValue(String countryValue) {
        selectByValue(countryDropdown, countryValue);
        return this;
    }

    public GuruNewToursRegisterPage selectCountryByIndex(int index) {
        selectByIndex(countryDropdown, index);
        return this;
    }

    public String getCountryOptionTextByIndex(int index) {
        List<WebElement> options = getSelect(countryDropdown).getOptions();
        if (index < 0 || index >= options.size()) {
            throw new IndexOutOfBoundsException("Country index out of range: " + index);
        }
        return options.get(index).getText().trim();
    }

    public String getSelectedCountry() {
        return getFirstSelectedOptionText(countryDropdown);
    }
}
