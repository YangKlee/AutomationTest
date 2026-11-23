package com.BTH6.pages;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.WebDriverWait;

import com.BTH6.base.ValidateHelper;

/**
 * POM cho trang My Info OrangeHRM
 */
public class MyInfoPage {

    private final WebDriver driver;
    private final ValidateHelper validateHelper;

    private final By firstNameInput = By.name("firstName");
    private final By middleNameInput = By.name("middleName");
    private final By lastNameInput = By.name("lastName");

    public MyInfoPage(WebDriver driver) {
        this.driver = driver;
        this.validateHelper = new ValidateHelper(driver);
    }

    public boolean isLoaded() {
        if (!validateHelper.verifyElementDisplayed(firstNameInput)) {
            return false;
        }
        try {
            new WebDriverWait(driver, Duration.ofSeconds(15))
                    .until(d -> !validateHelper.getAttribute(firstNameInput, "value").trim().isEmpty());
        } catch (Exception ignored) {
        }
        return true;
    }

    public String getFirstName() {
        return validateHelper.getAttribute(firstNameInput, "value");
    }

    public String getMiddleName() {
        return validateHelper.getAttribute(middleNameInput, "value");
    }

    public String getLastName() {
        return validateHelper.getAttribute(lastNameInput, "value");
    }

    public String getFullName() {
        return (getFirstName() + " " + getMiddleName() + " " + getLastName()).trim().replaceAll("\\s+", " ");
    }
}
