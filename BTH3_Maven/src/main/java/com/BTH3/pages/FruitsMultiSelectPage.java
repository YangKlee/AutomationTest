package com.BTH3.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import com.BTH3.base.BasePage;
import com.BTH3.utils.ConfigReader;

/**
 * Page Object cho trang demo Multi-Select dropdown trái cây trên JSBin.
 */
public class FruitsMultiSelectPage extends BasePage {

    // Locators
    private static final By FRUITS_SELECT = By.id("fruits");

    public FruitsMultiSelectPage(WebDriver driver) {
        super(driver);
    }

    // Business Actions
    public FruitsMultiSelectPage open() {
        openUrl(ConfigReader.getUrl("url.jsbin.fruits"));
        waitForVisible(FRUITS_SELECT);
        return this;
    }

    public boolean isMultipleSelect() {
        return getSelect(FRUITS_SELECT).isMultiple();
    }

    public int getOptionCount() {
        return getSelect(FRUITS_SELECT).getOptions().size();
    }

    public FruitsMultiSelectPage deselectAll() {
        getSelect(FRUITS_SELECT).deselectAll();
        return this;
    }

    public FruitsMultiSelectPage selectFruitByIndex(int index) {
        selectByIndex(FRUITS_SELECT, index);
        return this;
    }

    public FruitsMultiSelectPage deselectFruitByIndex(int index) {
        getSelect(FRUITS_SELECT).deselectByIndex(index);
        return this;
    }

    public int getSelectedCount() {
        return getSelect(FRUITS_SELECT).getAllSelectedOptions().size();
    }

    public boolean isOptionSelected(int index) {
        return getSelect(FRUITS_SELECT).getOptions().get(index).isSelected();
    }
}
