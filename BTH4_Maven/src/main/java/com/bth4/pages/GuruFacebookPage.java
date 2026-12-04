package com.bth4.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import com.bth4.base.BasePage;
import com.bth4.utils.ConfigReader;

/**
 * Page Object for Guru99 Facebook Checkbox Demo (https://demo.guru99.com/test/facebook.html).
 */
public class GuruFacebookPage extends BasePage {

    private final By keepMeLoggedInCheckbox = By.id("persist_box");

    public GuruFacebookPage(WebDriver driver) {
        super(driver);
    }

    public GuruFacebookPage open() {
        openUrl(ConfigReader.get("url.guru.facebook"));
        waitForClickable(keepMeLoggedInCheckbox);
        return this;
    }

    public GuruFacebookPage toggleKeepMeLoggedIn() {
        click(keepMeLoggedInCheckbox);
        return this;
    }

    public boolean isKeepMeLoggedInSelected() {
        return isSelected(keepMeLoggedInCheckbox);
    }
}
