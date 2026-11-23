package com.Autotesting.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import com.Autotesting.base.ValidateHelper;

public class GuruNewToursPage {

    private WebDriver driver;
    private ValidateHelper validateHelper;

    public static final String PAGE_URL = "https://demo.guru99.com/test/newtours/register.php";

    private By countryDropdown = By.name("country");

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
