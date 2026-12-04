package com.BTH3.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import com.BTH3.base.BasePage;

/**
 * Page Object cho màn hình thông tin cá nhân (My Info) trên OrangeHRM.
 */
public class OrangeHrmMyInfoPage extends BasePage {

    // Locators
    private static final By FIRST_NAME_INPUT = By.name("firstName");
    private static final By MIDDLE_NAME_INPUT = By.name("middleName");
    private static final By LAST_NAME_INPUT = By.name("lastName");

    public OrangeHrmMyInfoPage(WebDriver driver) {
        super(driver);
    }

    // Business Actions
    public OrangeHrmMyInfoPage waitForPersonalDetailsLoaded() {
        waitUntil(d -> {
            String value = d.findElement(FIRST_NAME_INPUT).getDomProperty("value");
            return value != null && !value.trim().isEmpty();
        });
        return this;
    }

    public String getFirstName() {
        return getInputValue(FIRST_NAME_INPUT);
    }

    public String getMiddleName() {
        return getInputValue(MIDDLE_NAME_INPUT);
    }

    public String getLastName() {
        return getInputValue(LAST_NAME_INPUT);
    }
}
