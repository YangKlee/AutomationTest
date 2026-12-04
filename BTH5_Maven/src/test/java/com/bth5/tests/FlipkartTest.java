package com.bth5.tests;

import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import com.bth5.base.BaseTest;
import com.bth5.pages.FlipkartCartPage;
import com.bth5.pages.FlipkartHomePage;
import com.bth5.pages.FlipkartProductPage;
import com.bth5.pages.FlipkartSearchResultsPage;
import com.bth5.utils.LogUtils;
import com.bth5.utils.TestDataReader;
import com.bth5.utils.TestDataReader.SearchTestData;

/**
 * Lab 2 - Suite 1: Kiểm thử luồng mua hàng trên Flipkart theo mô hình POM.
 */
public class FlipkartTest extends BaseTest {

    private SearchTestData searchData;
    private FlipkartHomePage homePage;
    private FlipkartSearchResultsPage resultsPage;
    private FlipkartProductPage productPage;
    private FlipkartCartPage cartPage;

    @BeforeClass(alwaysRun = true)
    public void initFlipkartSession() {
        searchData = TestDataReader.getSearchData("flipkart");
        homePage = new FlipkartHomePage(getDriver());
        homePage.open().closeLoginPopupIfPresent();
    }

    @Test(priority = 1)
    public void searchProduct() {
        LogUtils.info("[Flipkart] Bước 1: Tìm kiếm '" + searchData.keyword() + "'...");
        resultsPage = homePage.searchProduct(searchData.keyword());
        String title = resultsPage.waitForResults(searchData.expectedTitleKeyword());
        Assert.assertTrue(
            title.toLowerCase().contains(searchData.expectedTitleKeyword().toLowerCase()),
            "Không tìm thấy kết quả tìm kiếm cho '" + searchData.keyword() + "'! Tiêu đề: " + title
        );
    }

    @Test(priority = 2)
    public void selectProduct() {
        LogUtils.info("[Flipkart] Bước 2: Lựa chọn sản phẩm...");
        int count = resultsPage.getProductCount();
        Assert.assertTrue(count > 0, "Danh sách sản phẩm tìm kiếm bị trống!");
        productPage = resultsPage.selectFirstProduct();
    }

    @Test(priority = 3)
    public void addToCart() {
        LogUtils.info("[Flipkart] Bước 3: Thêm sản phẩm vào giỏ hàng...");
        cartPage = productPage.addToCart();
        Assert.assertTrue(
            cartPage.getCurrentUrl().contains("viewcart"),
            "Chưa điều hướng tới trang giỏ hàng Flipkart! URL: " + cartPage.getCurrentUrl()
        );
    }

    @Test(priority = 4)
    public void removeFromCart() {
        LogUtils.info("[Flipkart] Bước 4: Xóa sản phẩm khỏi giỏ hàng...");
        cartPage.ensureOnCartPage();
        boolean removed = cartPage.removeFirstItem();
        LogUtils.info("[Flipkart] Kết quả xóa sản phẩm khỏi giỏ hàng: " + (removed ? "Đã xóa" : "Giỏ hàng trống"));
    }
}
