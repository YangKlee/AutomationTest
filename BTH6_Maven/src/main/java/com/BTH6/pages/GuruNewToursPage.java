package com.BTH6.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import com.BTH6.base.ValidateHelper;

/**
 * POM cho Guru99 NewTours Country Dropdown - dùng Actions click trước khi chọn
 */
public class GuruNewToursPage {

    private final WebDriver driver;
    private final ValidateHelper validateHelper;

    public static final String PAGE_URL = "https://demo.guru99.com/test/newtours/register.php";

    private final By countryDropdown = By.name("country");

    public GuruNewToursPage(WebDriver driver) {
        this.driver = driver;
        this.validateHelper = new ValidateHelper(driver);
    }

    public void openPage() {
        driver.get(PAGE_URL);
        validateHelper.waitForPageLoaded();
    }

    public void selectCountryByText(String text) {
        validateHelper.selectOptionByText(countryDropdown, text);
    }

    public void selectCountryByValue(String value) {
        validateHelper.selectOptionByValue(countryDropdown, value);
    }

    public void selectCountryByIndex(int index) {
        validateHelper.selectOptionByIndex(countryDropdown, index);
    }

    public String getSelectedCountryText() {
        return validateHelper.getSelectedOptionText(countryDropdown);
    }

    public String getSelectedCountryValue() {
        return validateHelper.getSelectedOptionValue(countryDropdown);
    }
}
