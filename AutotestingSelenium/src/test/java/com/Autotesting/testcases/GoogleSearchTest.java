package com.Autotesting.testcases;

import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import com.Autotesting.base.BaseSetup;
import com.Autotesting.pages.GoogleSearchPage;

public class GoogleSearchTest extends BaseSetup {

    private GoogleSearchPage googleSearchPage;

    @BeforeClass
    public void setupTest() {
        googleSearchPage = new GoogleSearchPage(driver);
    }

    /**
     * BTH5 Lab01: TestNG Priority quy trình tìm kiếm Facebook trên Google
     */
    @Test(priority = 1)
    public void testOpenGoogleAndSearchFacebook() {
        googleSearchPage.openPage();
        googleSearchPage.search("Facebook");
        Assert.assertTrue(driver.getTitle().toLowerCase().contains("facebook"), "Tiêu đề không chứa từ khóa Facebook!");
        System.out.println("BTH5 Lab01 - Tìm kiếm Facebook thành công: " + driver.getTitle());
    }

    /**
     * BTH3 Lab04 GS_01: Tìm kiếm với từ khóa hợp lệ
     */
    @Test(priority = 2)
    public void testSearchValidKeyword() {
        googleSearchPage.openPage();
        String keyword = "Selenium Java";
        googleSearchPage.search(keyword);

        Assert.assertEquals(googleSearchPage.getSearchValue(), keyword);
        Assert.assertTrue(driver.getCurrentUrl().contains("/search"));
        Assert.assertTrue(googleSearchPage.isResultDisplayed(), "Kết quả tìm kiếm không hiển thị!");
    }

    /**
     * BTH3 Lab04 GS_02: Tìm kiếm với từ khóa tiếng Việt
     */
    @Test(priority = 3)
    public void testSearchVietnameseKeyword() {
        googleSearchPage.openPage();
        String keyword = "Quy Nhơn";
        googleSearchPage.search(keyword);

        Assert.assertEquals(googleSearchPage.getSearchValue(), keyword);
        Assert.assertTrue(googleSearchPage.isResultDisplayed(), "Kết quả tìm kiếm tiếng Việt không hiển thị!");
    }

    /**
     * BTH3 Lab04 GS_03: Tìm kiếm bằng nút bấm Google Search
     */
    @Test(priority = 4)
    public void testSearchByButton() {
        googleSearchPage.openPage();
        String keyword = "Java Tutorial";
        googleSearchPage.searchByButton(keyword);

        Assert.assertEquals(googleSearchPage.getSearchValue(), keyword);
        Assert.assertTrue(googleSearchPage.isResultDisplayed());
    }

    /**
     * BTH3 Lab04 GS_04: Tìm kiếm với chuỗi rỗng
     */
    @Test(priority = 5)
    public void testSearchEmptyKeyword() {
        googleSearchPage.openPage();
        googleSearchPage.searchEmpty();
        Assert.assertFalse(driver.getCurrentUrl().contains("/search?"), "Chuỗi rỗng không được chuyển hướng sang trang kết quả!");
    }

    /**
     * BTH3 Lab04 GS_05: Tìm kiếm với ký tự đặc biệt
     */
    @Test(priority = 6)
    public void testSearchSpecialCharacters() {
        googleSearchPage.openPage();
        String keyword = "@#$%^&*";
        googleSearchPage.search(keyword);

        Assert.assertTrue(driver.getCurrentUrl().contains("/search"));
        Assert.assertEquals(googleSearchPage.getSearchValue(), keyword);
    }

    /**
     * BTH3 Lab04 GS_06: Kiểm tra nội dung kết quả tìm kiếm
     */
    @Test(priority = 7)
    public void testSearchResultContent() {
        googleSearchPage.openPage();
        String keyword = "Selenium Java";
        googleSearchPage.search(keyword);

        String content = googleSearchPage.getResultText().toLowerCase();
        Assert.assertTrue(content.contains("selenium"), "Kết quả tìm kiếm không chứa từ khóa 'selenium'!");
    }

    /**
     * BTH3 Lab04 GS_07: Thay đổi từ khóa tìm kiếm
     */
    @Test(priority = 8)
    public void testChangeSearchKeyword() {
        googleSearchPage.openPage();
        googleSearchPage.search("Selenium");
        googleSearchPage.changeSearchKeyword("JUnit");

        Assert.assertEquals(googleSearchPage.getSearchValue(), "JUnit");
        Assert.assertTrue(googleSearchPage.isResultDisplayed());
    }
}
