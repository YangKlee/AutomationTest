package com.bth4.tests;

import java.util.List;

import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.Test;

import com.bth4.base.BaseTest;
import com.bth4.pages.GuruFacebookPage;
import com.bth4.pages.GuruNewToursRegisterPage;
import com.bth4.pages.GuruRadioCheckboxPage;
import com.bth4.pages.JsBinFruitsPage;
import com.bth4.pages.TrizenHomePage;
import com.bth4.utils.TestDataReader;

/**
 * Lab 03: Verify radio buttons, checkboxes, standard dropdowns, multi-select dropdowns, and Bootstrap dropdowns.
 */
public class Lab03RadioCheckboxDropdownTest extends BaseTest {

    @Test(description = "Verify Guru99 radio exclusivity and independent checkbox toggling")
    public void testGuruRadioAndCheckbox() {
        GuruRadioCheckboxPage page = new GuruRadioCheckboxPage(getDriver()).open();

        page.selectRadioOption1();
        Assert.assertTrue(page.isRadioOption1Selected(), "Radio Option 1 should be selected");

        page.selectRadioOption2();
        Assert.assertTrue(page.isRadioOption2Selected(), "Radio Option 2 should be selected");
        Assert.assertFalse(page.isRadioOption1Selected(), "Radio Option 1 should be deselected after selecting Option 2");

        page.toggleCheckbox1().toggleCheckbox3();
        Assert.assertTrue(page.isCheckbox1Selected(), "Checkbox 1 should be selected");
        Assert.assertTrue(page.isCheckbox3Selected(), "Checkbox 3 should be selected");

        page.toggleCheckbox1();
        Assert.assertFalse(page.isCheckbox1Selected(), "Checkbox 1 should be deselected after clicking again");
        Assert.assertTrue(page.isCheckbox3Selected(), "Checkbox 3 should remain selected");
    }

    @Test(description = "Verify Guru99 Facebook Keep me logged in checkbox toggle behavior")
    public void testFacebookKeepMeLoggedInCheckbox() {
        GuruFacebookPage facebookPage = new GuruFacebookPage(getDriver()).open();

        facebookPage.toggleKeepMeLoggedIn();
        Assert.assertTrue(facebookPage.isKeepMeLoggedInSelected(), "Checkbox should be checked after first click");

        facebookPage.toggleKeepMeLoggedIn();
        Assert.assertFalse(facebookPage.isKeepMeLoggedInSelected(), "Checkbox should be unchecked after second click");
    }

    @Test(description = "Verify Guru99 NewTours country dropdown selection by visible text, value, and index")
    public void testNewToursCountryDropdown() {
        String countryByText = TestDataReader.getString("lab03.countryByVisibleText");
        String countryByValue = TestDataReader.getString("lab03.countryByValue");
        int countryIndex = TestDataReader.getInt("lab03.countryByIndex");

        GuruNewToursRegisterPage registerPage = new GuruNewToursRegisterPage(getDriver()).open();

        registerPage.selectCountryByVisibleText(countryByText);
        Assert.assertEquals(registerPage.getSelectedCountry(), countryByText, "Country selection by visible text failed");

        registerPage.selectCountryByValue(countryByValue);
        Assert.assertEquals(registerPage.getSelectedCountry(), countryByValue, "Country selection by value failed");

        String expectedByIndex = registerPage.getCountryOptionTextByIndex(countryIndex);
        Assert.assertFalse(expectedByIndex.isEmpty(), "Expected country at index " + countryIndex + " should not be empty");
        registerPage.selectCountryByIndex(countryIndex);
        Assert.assertEquals(registerPage.getSelectedCountry(), expectedByIndex, "Country selection by index failed");
    }

    @Test(description = "Verify JSBin multi-select fruits dropdown selection and deselection")
    public void testJsBinMultiSelectFruitsDropdown() {
        String fruitByText = TestDataReader.getString("lab03.fruitByVisibleText");
        int fruitIndex = TestDataReader.getInt("lab03.fruitByIndex");
        String expectedFruitAtIndex = TestDataReader.getString("lab03.expectedFruitAtIndex1");

        JsBinFruitsPage fruitsPage = new JsBinFruitsPage(getDriver()).open();
        if (!fruitsPage.isFruitsDropdownAvailable()) {
            throw new SkipException("JSBin fruits dropdown unavailable (possibly blocked by Cloudflare or offline).");
        }

        Assert.assertTrue(fruitsPage.isMultiSelectSupported(), "Fruits dropdown should support multiple selections");

        fruitsPage.selectFruitByVisibleText(fruitByText)
                  .selectFruitByIndex(fruitIndex);

        List<String> selected = fruitsPage.getSelectedFruits();
        Assert.assertTrue(selected.contains(fruitByText), "Expected selected fruits to contain " + fruitByText);
        Assert.assertTrue(selected.contains(expectedFruitAtIndex), "Expected selected fruits to contain " + expectedFruitAtIndex);

        fruitsPage.deselectFruitByVisibleText(fruitByText);
        Assert.assertFalse(fruitsPage.getSelectedFruits().contains(fruitByText), fruitByText + " should be deselected");

        fruitsPage.deselectAllFruits();
        Assert.assertEquals(fruitsPage.getSelectedFruits().size(), 0, "All fruits should be deselected");
    }

    @Test(description = "Verify Trizen Bootstrap Select dropdown selection when page is available")
    public void testTrizenBootstrapDropdown() {
        TrizenHomePage trizenPage = new TrizenHomePage(getDriver()).open();
        if (trizenPage.isPageNotFound()) {
            throw new SkipException("Trizen demo URL returned 404 or is unavailable.");
        }

        String selectedOption = trizenPage.selectFirstAvailableBootstrapOption();
        String displayedText = trizenPage.getFirstVisibleBootstrapDropdownText();

        Assert.assertTrue(
                displayedText.contains(selectedOption),
                "Expected Bootstrap dropdown text '" + displayedText + "' to contain '" + selectedOption + "'");
    }
}
