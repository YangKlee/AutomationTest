package com.BTH3.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import com.BTH3.base.BasePage;
import com.BTH3.utils.ConfigReader;

/**
 * Page Object cho trang demo chọn ngày sinh và giới tính (Facebook demo trên Guru99).
 */
public class FacebookDemoPage extends BasePage {

    // Locators
    private static final By BIRTHDAY_DAY = By.name("birthday_day");
    private static final By BIRTHDAY_MONTH = By.name("birthday_month");
    private static final By BIRTHDAY_YEAR = By.name("birthday_year");
    private static final By FEMALE_RADIO = By.cssSelector("input[name='sex'][value='1']");
    private static final By MALE_RADIO = By.cssSelector("input[name='sex'][value='2']");

    public FacebookDemoPage(WebDriver driver) {
        super(driver);
    }

    // Business Actions
    public FacebookDemoPage open() {
        openUrl(ConfigReader.getUrl("url.guru99.facebook"));
        waitForVisible(BIRTHDAY_DAY);
        return this;
    }

    public FacebookDemoPage selectBirthday(String day, String month, String year) {
        selectByValue(BIRTHDAY_DAY, day);
        selectByValue(BIRTHDAY_MONTH, month);
        selectByValue(BIRTHDAY_YEAR, year);
        return this;
    }

    public String getSelectedDay() {
        return getSelect(BIRTHDAY_DAY).getFirstSelectedOption().getDomAttribute("value");
    }

    public String getSelectedMonth() {
        return getSelect(BIRTHDAY_MONTH).getFirstSelectedOption().getDomAttribute("value");
    }

    public String getSelectedYear() {
        return getSelect(BIRTHDAY_YEAR).getFirstSelectedOption().getDomAttribute("value");
    }

    public FacebookDemoPage selectFemale() {
        WebElement female = waitForPresence(FEMALE_RADIO);
        setChecked(female, true);
        return this;
    }

    public FacebookDemoPage selectMale() {
        WebElement male = waitForPresence(MALE_RADIO);
        setChecked(male, true);
        return this;
    }

    public boolean isFemaleSelected() {
        return waitForPresence(FEMALE_RADIO).isSelected();
    }

    public boolean isMaleSelected() {
        return waitForPresence(MALE_RADIO).isSelected();
    }
}
