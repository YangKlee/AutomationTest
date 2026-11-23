package com.BTH6.testcases;

import java.util.List;

import org.openqa.selenium.WebElement;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import com.BTH6.base.BaseSetup;
import com.BTH6.pages.DashboardPage;
import com.BTH6.pages.GoogleSearchPage;
import com.BTH6.pages.GuruAjaxPage;
import com.BTH6.pages.GuruNewToursPage;
import com.BTH6.pages.GuruRadioCheckboxPage;
import com.BTH6.pages.MyInfoPage;
import com.BTH6.pages.SignInPage;

/**
 * BTH6 - Thực hành lại các lab trước (Google Search, OrangeHRM, Guru99)
 * theo mô hình POM, sử dụng các phương thức của Actions class thay thế cho WebElement.
 */
public class BTH6_ActionPreviousLabsTest extends BaseSetup {

    private GoogleSearchPage googleSearchPage;
    private SignInPage signInPage;
    private DashboardPage dashboardPage;
    private MyInfoPage myInfoPage;
    private GuruRadioCheckboxPage radioCheckboxPage;
    private GuruAjaxPage ajaxPage;
    private GuruNewToursPage newToursPage;

    @BeforeClass
    public void setupTest() {
        googleSearchPage = new GoogleSearchPage(driver);
        signInPage = new SignInPage(driver);
        radioCheckboxPage = new GuruRadioCheckboxPage(driver);
        ajaxPage = new GuruAjaxPage(driver);
        newToursPage = new GuruNewToursPage(driver);
    }

    @Test(priority = 1)
    public void testGoogleSearchAnhTesterWithActions() {
        System.out.println("----- BTH6 Lab (Actions): Google Search 'Anh Tester' -----");
        googleSearchPage.openPage();
        String keyword = "Anh Tester";
        googleSearchPage.typeSearchKeyword(keyword);
        Assert.assertEquals(googleSearchPage.getSearchValue(), keyword,
                "Không nhập được từ khóa vào ô tìm kiếm bằng Actions!");

        googleSearchPage.submitSearchWithEnter();
        if (driver.getCurrentUrl().contains("/sorry")) {
            System.out.println("Google yêu cầu xác minh chống bot (/sorry) - dừng kiểm tra kết quả.");
            return;
        }

        Assert.assertEquals(googleSearchPage.getSearchValue(), keyword);
        Assert.assertTrue(driver.getCurrentUrl().contains("/search") || googleSearchPage.isResultDisplayed(),
                "Không tìm thấy kết quả tìm kiếm cho 'Anh Tester'!");
        System.out.println("Title sau khi tìm kiếm: " + driver.getTitle());
    }

    @Test(priority = 2)
    public void testOrangeHRMLoginAndMyInfoWithActions() {
        System.out.println("----- BTH6 Lab (Actions): OrangeHRM SignIn & My Info -----");
        signInPage.openPage();
        Assert.assertTrue(signInPage.verifySignInPageTitle("OrangeHRM"), "Tiêu đề trang OrangeHRM không đúng!");

        dashboardPage = signInPage.signIn("Admin", "admin123");
        Assert.assertTrue(dashboardPage.isDashboardLoaded(), "Đăng nhập OrangeHRM thất bại!");

        myInfoPage = dashboardPage.navigateToMyInfo();
        Assert.assertTrue(myInfoPage.isLoaded(), "Trang My Info chưa tải xong!");
        Assert.assertFalse(myInfoPage.getFirstName().isEmpty(), "First Name không được để trống!");
        System.out.println("OrangeHRM Full Name: " + myInfoPage.getFullName());
    }

    @Test(priority = 3)
    public void testGuruRadioCheckboxWithActions() {
        System.out.println("----- BTH6 Lab (Actions): Guru99 Radio & Checkbox -----");
        radioCheckboxPage.openPage();
        Assert.assertTrue(radioCheckboxPage.getRadioCount() >= 2, "Cần ít nhất 2 radio buttons!");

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
        System.out.println("----- BTH6 Lab (Actions): Guru99 Ajax & Country Dropdown -----");
        ajaxPage.openPage();
        ajaxPage.selectRadioYes();
        ajaxPage.clickCheckButton();
        Assert.assertTrue(ajaxPage.isRadioYesSelected(), "Radio 'Yes' phải được chọn!");

        List<WebElement> radios = ajaxPage.getAllRadioButtons();
        Assert.assertTrue(radios.size() > 0, "Không tìm thấy radio button nào!");

        newToursPage.openPage();
        newToursPage.selectCountryByText("VIETNAM");
        Assert.assertEquals(newToursPage.getSelectedCountryText(), "VIETNAM");

        newToursPage.selectCountryByValue("ALBANIA");
        Assert.assertEquals(newToursPage.getSelectedCountryValue(), "ALBANIA");
    }
}
