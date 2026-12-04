package com.BTH3.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;

import com.BTH3.base.BasePage;
import com.BTH3.utils.ConfigReader;

/**
 * Page Object cho trang demo Trizen (Bootstrap Select tùy biến).
 */
public class TrizenDropdownPage extends BasePage {

    public record DropdownSelectionResult(
            String expectedText,
            String buttonText,
            String underlyingSelectedText) {
    }

    // Locators
    private static final By BOOTSTRAP_SELECT_BUTTON = By.cssSelector(".bootstrap-select > button");
    private static final By PARENT_CONTAINER = By.xpath("..");
    private static final By AVAILABLE_OPTIONS = By.cssSelector(".dropdown-menu li:not(.disabled):not(.selected) a");
    private static final By UNDERLYING_SELECT = By.tagName("select");

    public TrizenDropdownPage(WebDriver driver) {
        super(driver);
    }

    // Business Actions
    public TrizenDropdownPage open() {
        openUrl(ConfigReader.getUrl("url.trizen.demo"));
        return this;
    }

    public DropdownSelectionResult selectFirstDifferentOption() {
        WebElement button = waitUntil(d -> {
            for (WebElement candidate : d.findElements(BOOTSTRAP_SELECT_BUTTON)) {
                if (candidate.isDisplayed() && candidate.isEnabled()) {
                    return candidate;
                }
            }
            return null;
        });

        WebElement dropdown = button.findElement(PARENT_CONTAINER);
        String previousText = button.getText().trim();
        click(button);

        WebElement option = waitUntil(d -> {
            for (WebElement candidate : dropdown.findElements(AVAILABLE_OPTIONS)) {
                String candidateText = candidate.getText().trim();
                if (candidate.isDisplayed() && candidate.isEnabled()
                        && !candidateText.isEmpty()
                        && !candidateText.equals(previousText)) {
                    return candidate;
                }
            }
            return null;
        });

        String expectedText = option.getText().trim();
        click(option);
        waitUntil(d -> button.getText().contains(expectedText));

        Select underlying = new Select(dropdown.findElement(UNDERLYING_SELECT));
        String underlyingText = underlying.getFirstSelectedOption().getText().trim();
        return new DropdownSelectionResult(expectedText, button.getText().trim(), underlyingText);
    }
}
