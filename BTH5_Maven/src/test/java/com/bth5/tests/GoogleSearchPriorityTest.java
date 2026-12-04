package com.bth5.tests;

import org.testng.Assert;
import org.testng.annotations.Test;

import com.bth5.base.BaseTest;
import com.bth5.pages.GoogleSearchPage;
import com.bth5.utils.LogUtils;
import com.bth5.utils.TestDataReader;
import com.bth5.utils.TestDataReader.SearchTestData;

/**
 * Lab 1: Priority test trong TestNG theo mô hình Page Object Model.
 */
public class GoogleSearchPriorityTest extends BaseTest {

    private GoogleSearchPage googleSearchPage;
    private SearchTestData searchData;

    @Test(priority = 1)
    public void verifyBrowserOpened() {
        Assert.assertNotNull(getDriver(), "WebDriver chưa được khởi tạo!");
        googleSearchPage = new GoogleSearchPage(getDriver());
        searchData = TestDataReader.getSearchData("google");
        LogUtils.info("[Lab1] Method 1: Trình duyệt và test data đã sẵn sàng.");
    }

    @Test(priority = 2)
    public void launchGoogle() {
        googleSearchPage.open();
        Assert.assertTrue(
            googleSearchPage.getCurrentUrl().toLowerCase().contains("google"),
            "Không thể điều hướng tới Google! URL hiện tại: " + googleSearchPage.getCurrentUrl()
        );
        LogUtils.info("[Lab1] Method 2: Đã truy cập Google.");
    }

    @Test(priority = 3)
    public void performSearch() {
        googleSearchPage.search(searchData.keyword());
        LogUtils.info("[Lab1] Method 3: Đã tìm kiếm từ khóa '" + searchData.keyword() + "'.");
    }

    @Test(priority = 4)
    public void verifyFacebookSearchPageTitle() {
        String actualTitle = googleSearchPage.waitForSearchTitle(searchData.expectedTitleKeyword());
        LogUtils.info("[Lab1] Method 4: Tiêu đề trang thực tế: " + actualTitle);

        Assert.assertTrue(
            actualTitle.toLowerCase().contains(searchData.expectedTitleKeyword().toLowerCase()),
            "Tiêu đề trang không chứa từ khóa '" + searchData.expectedTitleKeyword() + "'! Thực tế: " + actualTitle
        );
        Assert.assertTrue(
            googleSearchPage.isGoogleSearchTitle(searchData.expectedTitleKeyword()),
            "Trang hiện tại không phải trang tìm kiếm Google! Tiêu đề thực tế: " + actualTitle
        );
    }
}
