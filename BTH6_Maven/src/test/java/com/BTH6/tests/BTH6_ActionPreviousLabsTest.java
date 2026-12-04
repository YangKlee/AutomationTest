package com.BTH6.tests;

import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import com.BTH6.base.BaseTest;
import com.BTH6.pages.DashboardPage;
import com.BTH6.pages.GoogleSearchPage;
import com.BTH6.pages.GuruAjaxPage;
import com.BTH6.pages.GuruNewToursPage;
import com.BTH6.pages.GuruRadioCheckboxPage;
import com.BTH6.pages.MyInfoPage;
import com.BTH6.pages.SignInPage;
import com.BTH6.utils.LogUtils;
import com.BTH6.utils.TestDataReader;

/**
 * BTH6 - Thực hành lại các lab trước (Google Search, OrangeHRM, Guru99)
 * theo mô hình POM chuẩn 5 tầng, sử dụng Actions class thông qua BasePage.
 */
public class BTH6_ActionPreviousLabsTest extends BaseTest {

    private GoogleSearchPage googleSearchPage;
    private SignInPage signInPage;
    private DashboardPage dashboardPage;
    private MyInfoPage myInfoPage;
    private GuruRadioCheckboxPage radioCheckboxPage;
    private GuruAjaxPage ajaxPage;
    private GuruNewToursPage newToursPage;

    @BeforeClass(alwaysRun = true)
    public void initPages() {
        googleSearchPage = new GoogleSearchPage(getDriver());
        signInPage = new SignInPage(getDriver());
        radioCheckboxPage = new GuruRadioCheckboxPage(getDriver());
        ajaxPage = new GuruAjaxPage(getDriver());
        newToursPage = new GuruNewToursPage(getDriver());
    }

    @Test(priority = 1)
    public void testGoogleSearchAnhTesterWithActions() {
        LogUtils.step("Google Search với từ khóa từ testdata.json");
        googleSearchPage.openPage();
        String keyword = TestDataReader.getString("previousLabs.google.keyword");

        googleSearchPage.typeSearchKeyword(keyword);
        Assert.assertEquals(googleSearchPage.getSearchValue(), keyword,
                "Không nhập được từ khóa vào ô tìm kiếm bằng Actions!");

        googleSearchPage.submitSearchWithEnter();
        if (googleSearchPage.isBotVerificationTriggered()) {
            LogUtils.warn("Google yêu cầu xác minh chống bot (/sorry) - dừng kiểm tra kết quả.");
            return;
        }

        Assert.assertEquals(googleSearchPage.getSearchValue(), keyword);
        Assert.assertTrue(googleSearchPage.hasSearchResultsOrSearchUrl(),
                "Không tìm thấy kết quả tìm kiếm cho '" + keyword + "'!");
        LogUtils.info("Title sau khi tìm kiếm: " + googleSearchPage.getPageTitle());
    }

    @Test(priority = 2)
    public void testOrangeHRMLoginAndMyInfoWithActions() {
        LogUtils.step("OrangeHRM SignIn & kiểm tra trang My Info");
        signInPage.openPage();
        Assert.assertTrue(
                signInPage.isTitleMatching(TestDataReader.getString("previousLabs.orangehrm.expectedTitle")),
                "Tiêu đề trang OrangeHRM không đúng!"
        );

        dashboardPage = signInPage.loginAs(
                TestDataReader.getString("previousLabs.orangehrm.username"),
                TestDataReader.getString("previousLabs.orangehrm.password")
        );
        Assert.assertTrue(dashboardPage.isDashboardLoaded(), "Đăng nhập OrangeHRM thất bại!");

        myInfoPage = dashboardPage.navigateToMyInfo();
        Assert.assertTrue(myInfoPage.isLoaded(), "Trang My Info chưa tải xong!");
        Assert.assertFalse(myInfoPage.getFirstName().isEmpty(), "First Name không được để trống!");
        LogUtils.info("OrangeHRM Full Name: " + myInfoPage.getFullName());
    }

    @Test(priority = 3)
    public void testGuruRadioCheckboxWithActions() {
        LogUtils.step("Guru99 Radio & Checkbox với Actions");
        radioCheckboxPage.openPage();
        int minRadios = TestDataReader.getInt("previousLabs.guru.minRadioCount");
        Assert.assertTrue(radioCheckboxPage.getRadioCount() >= minRadios,
                "Cần ít nhất " + minRadios + " radio buttons!");

        radioCheckboxPage.selectRadio(0);
        Assert.assertTrue(radioCheckboxPage.isRadioSelected(0));

        radioCheckboxPage.selectRadio(1);
        Assert.assertTrue(radioCheckboxPage.isRadioSelected(1));
        Assert.assertFalse(radioCheckboxPage.isRadioSelected(0));

        radioCheckboxPage.setCheckbox(0, true);
        radioCheckboxPage.setCheckbox(1, true);
        Assert.assertTrue(radioCheckboxPage.isCheckboxSelected(0));
        Assert.assertTrue(radioCheckboxPage.isCheckboxSelected(1));

        radioCheckboxPage.setCheckbox(0, false);
        Assert.assertFalse(radioCheckboxPage.isCheckboxSelected(0));
        Assert.assertTrue(radioCheckboxPage.isCheckboxSelected(1));
    }

    @Test(priority = 4)
    public void testGuruAjaxAndDropdownWithActions() {
        LogUtils.step("Guru99 Ajax Radio & Country Dropdown");
        ajaxPage.openPage();
        ajaxPage.selectRadioYes();
        ajaxPage.clickCheckButton();
        Assert.assertTrue(ajaxPage.isRadioYesSelected(), "Radio 'Yes' phải được chọn!");
        Assert.assertTrue(ajaxPage.getRadioButtonCount() > 0, "Không tìm thấy radio button nào!");

        String countryByText = TestDataReader.getString("previousLabs.guru.countryByText");
        String countryByValue = TestDataReader.getString("previousLabs.guru.countryByValue");

        newToursPage.openPage();
        newToursPage.selectCountryByText(countryByText);
        Assert.assertEquals(newToursPage.getSelectedCountryText(), countryByText);

        newToursPage.selectCountryByValue(countryByValue);
        Assert.assertEquals(newToursPage.getSelectedCountryValue(), countryByValue);
    }
}
