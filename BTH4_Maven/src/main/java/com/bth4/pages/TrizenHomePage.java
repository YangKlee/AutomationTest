package com.bth4.pages;

import java.time.Duration;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;

import com.bth4.base.BasePage;
import com.bth4.utils.ConfigReader;

/**
 * Page Object for Trizen Bootstrap Select Demo.
 */
public class TrizenHomePage extends BasePage {

    private final By bodyTag = By.tagName("body");
    private final By bootstrapSelectContainers = By.cssSelector(".bootstrap-select");
    private final By dropdownToggleButton = By.cssSelector("button.dropdown-toggle");
    private final By selectableOptions = By.cssSelector(".dropdown-menu li:not(.disabled):not(.selected) a");

    public TrizenHomePage(WebDriver driver) {
        super(driver);
    }

    public TrizenHomePage open() {
        openUrl(ConfigReader.get("url.trizen.home"));
        return this;
    }

    public boolean isPageNotFound() {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(8)).until(d -> {
                String title = d.getTitle();
                if (title != null && title.contains("404")) {
                    return true;
                }
                List<WebElement> bodies = d.findElements(bodyTag);
                if (bodies.isEmpty()) {
                    return false;
                }
                String text = bodies.get(0).getText();
                if (containsNotFoundText(text)) {
                    return true;
                }
                for (WebElement el : d.findElements(bootstrapSelectContainers)) {
                    if (el.isDisplayed()) {
                        return true;
                    }
                }
                return false;
            });

            String title = getPageTitle();
            if (title != null && title.contains("404")) {
                return true;
            }
            String bodyText = driver.findElement(bodyTag).getText();
            return containsNotFoundText(bodyText);
        } catch (RuntimeException e) {
            return true;
        }
    }

    private boolean containsNotFoundText(String text) {
        return text != null && (text.contains("That page isn’t here")
                || text.contains("That page isn't here")
                || text.contains("404"));
    }

    public String selectFirstAvailableBootstrapOption() {
        WebElement dropdown = findFirstVisibleBootstrapDropdown();
        scrollToCenter(dropdown);
        dropdown.findElement(dropdownToggleButton).click();

        WebElement option = new WebDriverWait(driver, Duration.ofSeconds(10)).until(d -> {
            for (WebElement candidate : dropdown.findElements(selectableOptions)) {
                if (candidate.isDisplayed() && candidate.isEnabled() && !candidate.getText().trim().isEmpty()) {
                    return candidate;
                }
            }
            return null;
        });

        String optionText = option.getText().trim();
        option.click();
        return optionText;
    }

    public String getFirstVisibleBootstrapDropdownText() {
        WebElement dropdown = findFirstVisibleBootstrapDropdown();
        return dropdown.findElement(dropdownToggleButton).getText().trim();
    }

    private WebElement findFirstVisibleBootstrapDropdown() {
        try {
            return new WebDriverWait(driver, Duration.ofSeconds(10)).until(d -> {
                for (WebElement element : d.findElements(bootstrapSelectContainers)) {
                    if (element.isDisplayed()) {
                        return element;
                    }
                }
                return null;
            });
        } catch (TimeoutException e) {
            throw new IllegalStateException("No visible Bootstrap Select dropdown found on Trizen page", e);
        }
    }
}
