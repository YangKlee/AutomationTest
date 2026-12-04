package com.BTH6.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import com.BTH6.base.BasePage;
import com.BTH6.utils.ConfigReader;

/**
 * Page Object cho Guru99 NewTours Country Dropdown.
 */
public class GuruNewToursPage extends BasePage {

    // ==================== LOCATORS ====================
    private final By countryDropdown = By.name("country");

    public GuruNewToursPage(WebDriver driver) {
        super(driver);
    }

    // ==================== BUSINESS METHODS ====================

    public void openPage() {
        openUrl(ConfigReader.get("url.guru.newtours"));
    }

    public void selectCountryByText(String text) {
        selectOptionByText(countryDropdown, text);
    }

    public void selectCountryByValue(String value) {
        selectOptionByValue(countryDropdown, value);
    }

    public void selectCountryByIndex(int index) {
        selectOptionByIndex(countryDropdown, index);
    }

    public String getSelectedCountryText() {
        return getSelectedOptionText(countryDropdown);
    }

    public String getSelectedCountryValue() {
        return getSelectedOptionValue(countryDropdown);
    }
}
