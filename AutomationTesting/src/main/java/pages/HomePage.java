package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import base.BasePage;
import utils.ConfigReader;

/**
 * Page Object dai dien cho trang chu AutomationExercise.
 */
public class HomePage extends BasePage {

    private static final By LOGO_IMAGE = By.cssSelector("div.logo.pull-left a[href='/'] img");

    public HomePage(WebDriver driver) {
        super(driver);
    }

    public HomePage open() {
        openUrl(ConfigReader.getBaseUrl());
        return this;
    }

    public boolean isHomePageVisible() {
        return isElementDisplayed(LOGO_IMAGE) && getPageTitle().contains("Automation Exercise");
    }
}
