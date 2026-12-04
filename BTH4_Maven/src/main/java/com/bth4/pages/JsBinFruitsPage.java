package com.bth4.pages;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import com.bth4.base.BasePage;
import com.bth4.utils.ConfigReader;

/**
 * Page Object for JSBin Multi-Select Fruits Demo (http://jsbin.com/osebed/2).
 */
public class JsBinFruitsPage extends BasePage {

    private final By fruitsDropdown = By.id("fruits");

    public JsBinFruitsPage(WebDriver driver) {
        super(driver);
    }

    public JsBinFruitsPage open() {
        openUrl(ConfigReader.get("url.jsbin.fruits"));
        return this;
    }

    public boolean isFruitsDropdownAvailable() {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(5))
                    .until(ExpectedConditions.elementToBeClickable(fruitsDropdown));
            return true;
        } catch (RuntimeException e) {
            return false;
        }
    }

    public boolean isMultiSelectSupported() {
        return getSelect(fruitsDropdown).isMultiple();
    }

    public JsBinFruitsPage selectFruitByVisibleText(String fruitName) {
        selectByVisibleText(fruitsDropdown, fruitName);
        return this;
    }

    public JsBinFruitsPage selectFruitByIndex(int index) {
        selectByIndex(fruitsDropdown, index);
        return this;
    }

    public JsBinFruitsPage deselectFruitByVisibleText(String fruitName) {
        getSelect(fruitsDropdown).deselectByVisibleText(fruitName);
        return this;
    }

    public JsBinFruitsPage deselectAllFruits() {
        getSelect(fruitsDropdown).deselectAll();
        return this;
    }

    public List<String> getSelectedFruits() {
        List<WebElement> selected = getSelect(fruitsDropdown).getAllSelectedOptions();
        List<String> names = new ArrayList<>(selected.size());
        for (WebElement option : selected) {
            names.add(option.getText().trim());
        }
        return names;
    }
}
