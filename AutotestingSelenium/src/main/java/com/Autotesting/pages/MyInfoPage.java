package com.Autotesting.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import com.Autotesting.base.ValidateHelper;

public class MyInfoPage {

    private WebDriver driver;
    private ValidateHelper validateHelper;

    // Locators
    private By firstNameInput = By.name("firstName");
    private By middleNameInput = By.name("middleName");
    private By lastNameInput = By.name("lastName");
    private By detailsHeader = By.xpath("//h6[contains(.,'Personal Details')]");

    public MyInfoPage(WebDriver driver) {
        this.driver = driver;
        this.validateHelper = new ValidateHelper(driver);
    }

    public boolean isLoaded() {
        return validateHelper.verifyElementDisplayed(firstNameInput);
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
