package com.BTH3.tests;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;

import com.BTH3.base.BaseTest;
import com.BTH3.pages.FacebookDemoPage;
import com.BTH3.pages.FruitsMultiSelectPage;
import com.BTH3.pages.GuruRadioCheckboxPage;
import com.BTH3.pages.MercuryRegisterPage;
import com.BTH3.pages.TrizenDropdownPage;
import com.BTH3.pages.TrizenDropdownPage.DropdownSelectionResult;
import com.BTH3.utils.LogUtils;
import com.BTH3.utils.TestDataReader;

/**
 * Lab03: Kiểm thử Radio, Checkbox, Multi-Select, Dropdown đơn và Bootstrap Select tùy biến.
 */
@Tag("e2e")
class Lab03FormControlsTest extends BaseTest {

    private static final Logger LOG = LogUtils.getLogger(Lab03FormControlsTest.class);
    private static final String TEST_DATA = "formcontrols.properties";

    @Test
    void testRadioAndCheckbox() {
        GuruRadioCheckboxPage page = new GuruRadioCheckboxPage(driver).open();

        int radioCount = page.getRadioCount();
        assertTrue(radioCount > 1, "Cần nhiều hơn một radio button");
        for (int i = 0; i < radioCount; i++) {
            page.selectRadioAt(i);
            assertTrue(page.areOtherRadiosDeselected(i), "Radio button phải loại trừ lẫn nhau");
        }

        int checkboxCount = page.getCheckboxCount();
        assertTrue(checkboxCount >= 2, "Cần ít nhất hai checkbox để thử chọn độc lập");
        page.setAllCheckboxes(true);
        page.setCheckboxAt(0, false);
        assertFalse(page.isCheckboxSelected(0), "Checkbox đầu tiên phải được bỏ chọn");
        for (int i = 1; i < checkboxCount; i++) {
            assertTrue(page.isCheckboxSelected(i), "Bỏ chọn một checkbox không được ảnh hưởng checkbox khác");
        }
        page.setAllCheckboxes(false);
    }

    @Test
    void testMultipleSelectFruits() {
        int minOptions = TestDataReader.getInt(TEST_DATA, "fruits.minOptions");
        FruitsMultiSelectPage page = new FruitsMultiSelectPage(driver).open();

        assertTrue(page.isMultipleSelect(), "Dropdown fruits phải cho phép chọn nhiều");
        assertTrue(page.getOptionCount() >= minOptions, "Dropdown fruits không đủ lựa chọn");

        page.deselectAll()
                .selectFruitByIndex(0)
                .selectFruitByIndex(1);
        assertEquals(2, page.getSelectedCount(), "Phải chọn đủ hai loại trái cây");

        page.deselectFruitByIndex(0);
        assertEquals(1, page.getSelectedCount(), "Phải còn lại một mục được chọn");
        assertTrue(page.isOptionSelected(1), "Mục thứ hai vẫn phải được chọn");

        page.selectFruitByIndex(2);
        assertEquals(2, page.getSelectedCount(), "Phải thêm được lựa chọn thứ ba");

        page.deselectAll();
        assertEquals(0, page.getSelectedCount(), "deselectAll phải bỏ chọn toàn bộ");
    }

    @Test
    void testFacebookBirthdayAndGender() {
        String day = TestDataReader.getString(TEST_DATA, "facebook.birthday.day");
        String month = TestDataReader.getString(TEST_DATA, "facebook.birthday.month");
        String year = TestDataReader.getString(TEST_DATA, "facebook.birthday.year");

        FacebookDemoPage page = new FacebookDemoPage(driver)
                .open()
                .selectBirthday(day, month, year);

        assertEquals(day, page.getSelectedDay());
        assertEquals(month, page.getSelectedMonth());
        assertEquals(year, page.getSelectedYear());

        page.selectFemale().selectMale();
        assertFalse(page.isFemaleSelected(), "Chọn Nam phải bỏ chọn Nữ");
        assertTrue(page.isMaleSelected(), "Radio Nam phải được chọn");
    }

    @Test
    void testMercuryToursCountryDropdown() {
        String countryText = TestDataReader.getString(TEST_DATA, "mercury.country.visibleText");
        String countryValue = TestDataReader.getString(TEST_DATA, "mercury.country.value");
        int firstIndex = TestDataReader.getInt(TEST_DATA, "mercury.country.firstIndex");

        MercuryRegisterPage page = new MercuryRegisterPage(driver).open();
        assertFalse(page.isCountryMultiple(), "Country phải là dropdown đơn");

        page.selectCountryByVisibleText(countryText);
        assertEquals(countryText, page.getSelectedCountryText());

        page.selectCountryByValue(countryValue);
        assertEquals(countryValue, page.getSelectedCountryValue());

        page.selectCountryByIndex(firstIndex);
        assertTrue(page.isCountryOptionSelected(firstIndex), "Phải chọn được mục theo index");
    }

    @Test
    void testTrizenCustomDropdown() {
        TrizenDropdownPage page = new TrizenDropdownPage(driver).open();
        DropdownSelectionResult result = page.selectFirstDifferentOption();

        LOG.info("Trizen đã chọn: {}", result.expectedText());
        assertTrue(result.buttonText().contains(result.expectedText()),
                "Nhãn trên nút Bootstrap Select phải cập nhật theo lựa chọn mới");
        assertEquals(result.expectedText(), result.underlyingSelectedText(),
                "Dropdown tùy biến phải đồng bộ với thẻ select gốc");
    }
}
