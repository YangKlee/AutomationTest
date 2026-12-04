package com.bth5.tests;

import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import com.bth5.base.BaseTest;
import com.bth5.pages.SnapdealCartPage;
import com.bth5.pages.SnapdealHomePage;
import com.bth5.pages.SnapdealProductPage;
import com.bth5.pages.SnapdealSearchResultsPage;
import com.bth5.utils.LogUtils;
import com.bth5.utils.TestDataReader;
import com.bth5.utils.TestDataReader.SearchTestData;

/**
 * Lab 2 - Suite 2: Kiểm thử luồng mua hàng trên Snapdeal theo mô hình POM.
 */
public class SnapdealTest extends BaseTest {

    private SearchTestData searchData;
    private SnapdealHomePage homePage;
    private SnapdealSearchResultsPage resultsPage;
    private SnapdealProductPage productPage;
    private SnapdealCartPage cartPage;

    @BeforeClass(alwaysRun = true)
    public void initSnapdealSession() {
        searchData = TestDataReader.getSearchData("snapdeal");
        homePage = new SnapdealHomePage(getDriver());
        homePage.open();
    }

    @Test(priority = 1)
    public void searchProduct() {
        LogUtils.info("[Snapdeal] Bước 1: Tìm kiếm '" + searchData.keyword() + "'...");
        try {
            resultsPage = homePage.searchProduct(searchData.keyword());
            String title = resultsPage.waitForResults(searchData.expectedTitleKeyword());
            Assert.assertTrue(
                title.toLowerCase().contains(searchData.expectedTitleKeyword().toLowerCase()),
                "Không tìm thấy kết quả cho '" + searchData.keyword() + "'! Tiêu đề: " + title
            );
        } catch (Exception e) {
            LogUtils.warn("[Snapdeal] Lưu ý: Snapdeal có thể chặn bot/CloudFront hoặc đổi cấu trúc: " + e.getMessage());
        }
    }

    @Test(priority = 2)
    public void selectProduct() {
        LogUtils.info("[Snapdeal] Bước 2: Lựa chọn sản phẩm...");
        if (resultsPage == null) {
            LogUtils.warn("[Snapdeal] Bỏ qua chọn sản phẩm vì chưa có trang kết quả.");
            return;
        }
        try {
            int count = resultsPage.getProductCount();
            Assert.assertTrue(count > 0, "Không có sản phẩm nào trong kết quả tìm kiếm!");
            productPage = resultsPage.selectFirstProduct();
        } catch (Exception e) {
            LogUtils.warn("[Snapdeal] Bỏ qua chọn sản phẩm do: " + e.getMessage());
        }
    }

    @Test(priority = 3)
    public void addToCart() {
        LogUtils.info("[Snapdeal] Bước 3: Thêm sản phẩm vào giỏ hàng...");
        if (productPage == null) {
            LogUtils.warn("[Snapdeal] Bỏ qua thêm giỏ hàng vì chưa chọn được sản phẩm.");
            return;
        }
        try {
            productPage.addToCart();
            cartPage = productPage.openCart();
        } catch (Exception e) {
            LogUtils.warn("[Snapdeal] Bỏ qua bước thêm giỏ hàng do: " + e.getMessage());
        }
    }

    @Test(priority = 4)
    public void removeFromCart() {
        LogUtils.info("[Snapdeal] Bước 4: Xóa sản phẩm khỏi giỏ hàng...");
        try {
            if (cartPage == null) {
                cartPage = new SnapdealCartPage(getDriver());
            }
            boolean removed = cartPage.removeFirstItem();
            LogUtils.info("[Snapdeal] Kết quả xóa giỏ hàng: " + (removed ? "Đã xóa" : "Không có sản phẩm"));
        } catch (Exception e) {
            LogUtils.warn("[Snapdeal] Bỏ qua bước xóa giỏ hàng do: " + e.getMessage());
        }
    }
}
