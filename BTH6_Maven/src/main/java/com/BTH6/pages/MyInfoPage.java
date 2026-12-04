package com.BTH6.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import com.BTH6.base.BasePage;
import com.BTH6.utils.ConfigReader;

/**
 * Page Object cho trang My Info OrangeHRM.
 */
public class MyInfoPage extends BasePage {

    // ==================== LOCATORS ====================
    private final By firstNameInput = By.name("firstName");
    private final By middleNameInput = By.name("middleName");
    private final By lastNameInput = By.name("lastName");

    public MyInfoPage(WebDriver driver) {
        super(driver);
    }

    // ==================== BUSINESS METHODS ====================

    public boolean isLoaded() {
        if (!isElementDisplayed(firstNameInput)) {
            return false;
        }
        try {
            waitForCondition(
                    d -> !getAttribute(firstNameInput, "value").trim().isEmpty(),
                    ConfigReader.getExplicitWait()
            );
        } catch (Exception ignored) {
        }
        return true;
    }

    public String getFirstName() {
        return getAttribute(firstNameInput, "value");
    }

    public String getMiddleName() {
        return getAttribute(middleNameInput, "value");
    }

    public String getLastName() {
        return getAttribute(lastNameInput, "value");
    }

    public String getFullName() {
        return (getFirstName() + " " + getMiddleName() + " " + getLastName()).trim().replaceAll("\\s+", " ");
    }
}
