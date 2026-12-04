package com.bth4.pages;

import java.util.ArrayList;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import com.bth4.base.BasePage;
import com.bth4.utils.ConfigReader;

/**
 * Page Object for Guru99 Ajax Radio Demo (https://demo.guru99.com/test/ajax.html).
 */
public class GuruAjaxPage extends BasePage {

    private final By yesRadio = By.id("yes");
    private final By noRadio = By.id("no");
    private final By allRadios = By.name("name");
    private final By checkButton = By.id("buttoncheck");
    private final By resetButton = By.cssSelector("input[type='reset']");
    private final By resultMessage = By.cssSelector("p.radiobutton");

    public GuruAjaxPage(WebDriver driver) {
        super(driver);
    }

    public GuruAjaxPage open() {
        openUrl(ConfigReader.get("url.guru.ajax"));
        waitForPresenceAll(allRadios);
        return this;
    }

    public GuruAjaxPage selectYesRadio() {
        click(yesRadio);
        return this;
    }

    public GuruAjaxPage selectNoRadio() {
        click(noRadio);
        return this;
    }

    public GuruAjaxPage selectRadioByOption(String option) {
        if ("yes".equalsIgnoreCase(option)) {
            return selectYesRadio();
        }
        if ("no".equalsIgnoreCase(option)) {
            return selectNoRadio();
        }
        throw new IllegalArgumentException("Unsupported radio option: " + option);
    }

    public GuruAjaxPage clickCheckButton() {
        click(checkButton);
        return this;
    }

    public GuruAjaxPage clickResetButton() {
        click(resetButton);
        return this;
    }

    public boolean isYesRadioSelected() {
        return isSelected(yesRadio);
    }

    public String getResultMessage() {
        return wait.until(d -> {
            WebElement element = d.findElement(resultMessage);
            String text = element.getText().trim();
            return text.isEmpty() ? null : text;
        });
    }

    public int getRadioButtonCount() {
        return waitForPresenceAll(allRadios).size();
    }

    public List<String> getRadioButtonValues() {
        List<WebElement> elements = waitForPresenceAll(allRadios);
        List<String> values = new ArrayList<>(elements.size());
        for (WebElement element : elements) {
            values.add(element.getAttribute("value"));
        }
        return values;
    }
}
