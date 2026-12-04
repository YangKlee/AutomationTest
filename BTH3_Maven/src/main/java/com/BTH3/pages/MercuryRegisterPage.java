package com.BTH3.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import com.BTH3.base.BasePage;
import com.BTH3.utils.ConfigReader;

/**
 * Page Object cho màn hình đăng ký Mercury Tours (dropdown quốc gia).
 */
public class MercuryRegisterPage extends BasePage {

    // Locators
    private static final By COUNTRY_SELECT = By.name("country");

    public MercuryRegisterPage(WebDriver driver) {
        super(driver);
    }

    // Business Actions
    public MercuryRegisterPage open() {
        openUrl(ConfigReader.getUrl("url.mercury.register"));
        waitForVisible(COUNTRY_SELECT);
        return this;
    }

    public boolean isCountryMultiple() {
        return getSelect(COUNTRY_SELECT).isMultiple();
    }

    public MercuryRegisterPage selectCountryByVisibleText(String text) {
        selectByVisibleText(COUNTRY_SELECT, text);
        return this;
    }

    public MercuryRegisterPage selectCountryByValue(String value) {
        selectByValue(COUNTRY_SELECT, value);
        return this;
    }

    public MercuryRegisterPage selectCountryByIndex(int index) {
        selectByIndex(COUNTRY_SELECT, index);
        return this;
    }

    public String getSelectedCountryText() {
        return getSelect(COUNTRY_SELECT).getFirstSelectedOption().getText().trim();
    }

    public String getSelectedCountryValue() {
        return getSelect(COUNTRY_SELECT).getFirstSelectedOption().getDomAttribute("value");
    }

    public boolean isCountryOptionSelected(int index) {
        return getSelect(COUNTRY_SELECT).getOptions().get(index).isSelected();
    }
}
