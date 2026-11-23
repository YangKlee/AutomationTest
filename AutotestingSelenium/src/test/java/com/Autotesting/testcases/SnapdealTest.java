package com.Autotesting.testcases;

import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import com.Autotesting.base.BaseSetup;
import com.Autotesting.pages.SnapdealPage;

public class SnapdealTest extends BaseSetup {

    private SnapdealPage snapdealPage;

    @BeforeClass
    public void setupTest() {
        snapdealPage = new SnapdealPage(driver);
        snapdealPage.openPage();
    }

    @Test(priority = 1)
    public void testSearchProduct() {
        System.out.println("[SnapdealTest] Bước 1: Tìm kiếm sản phẩm watch...");
        snapdealPage.searchProduct("watch");
        Assert.assertTrue(snapdealPage.getPageTitle().toLowerCase().contains("watch"), "Không tìm thấy kết quả tìm kiếm cho 'watch'!");
    }

    @Test(priority = 2)
    public void testSelectProduct() {
        System.out.println("[SnapdealTest] Bước 2: Chọn sản phẩm đầu tiên...");
        snapdealPage.selectFirstProduct();
    }

    @Test(priority = 3)
    public void testAddToCart() {
        System.out.println("[SnapdealTest] Bước 3: Thêm vào giỏ hàng...");
        snapdealPage.addToCart();
    }

    @Test(priority = 4)
    public void testRemoveFromCart() {
        System.out.println("[SnapdealTest] Bước 4: Xóa khỏi giỏ hàng...");
        snapdealPage.removeFromCart();
    }
}
