package com.Autotesting.testcases;

import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import com.Autotesting.base.BaseSetup;
import com.Autotesting.pages.FlipkartPage;

public class FlipkartTest extends BaseSetup {

    private FlipkartPage flipkartPage;

    @BeforeClass
    public void setupTest() {
        flipkartPage = new FlipkartPage(driver);
        flipkartPage.openPage();
    }

    @Test(priority = 1)
    public void testSearchProduct() {
        System.out.println("[FlipkartTest] Bước 1: Tìm kiếm sản phẩm laptop...");
        flipkartPage.searchProduct("laptop");
        Assert.assertTrue(flipkartPage.getPageTitle().toLowerCase().contains("laptop"), "Không tìm thấy kết quả tìm kiếm cho 'laptop'!");
    }

    @Test(priority = 2)
    public void testSelectProduct() {
        System.out.println("[FlipkartTest] Bước 2: Chọn sản phẩm đầu tiên...");
        flipkartPage.selectFirstProduct();
    }

    @Test(priority = 3)
    public void testAddToCart() {
        System.out.println("[FlipkartTest] Bước 3: Thêm vào giỏ hàng...");
        flipkartPage.addToCart();
    }

    @Test(priority = 4)
    public void testRemoveFromCart() {
        System.out.println("[FlipkartTest] Bước 4: Xóa khỏi giỏ hàng...");
        flipkartPage.removeFromCart();
    }
}
