package tests;

import java.util.List;

import org.testng.Assert;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

import base.BaseTest;
import pages.HomePage;
import pages.ProductDetailPage;
import pages.ProductsPage;
import pages.ProductsPage.ProductSummary;
import utils.LogUtils;

/**
 * Kiem thu xac minh tat ca san pham va thong tin chi tiet san pham tren trang Products & Product Detail.
 */
public class ProductVerificationTest extends BaseTest {

    @Test(priority = 1,
            description = "Xac minh tat ca san pham xuat hien day du ten, gia, anh va lien ket chi tiet tren trang Products")
    public void testVerifyAllProductsAppearOnProductsPage() {
        HomePage homePage = new HomePage(getDriver()).open();
        Assert.assertTrue(homePage.isHomePageVisible(), "Trang chu phai hien thi.");

        ProductsPage productsPage = homePage.goToProductsPage();
        Assert.assertTrue(productsPage.isAllProductsPageVisible(), "Trang ALL PRODUCTS phai hien thi.");

        List<ProductSummary> products = productsPage.getAllProductSummaries();
        Assert.assertTrue(products.size() > 0, "Danh sach san pham tren trang Products khong duoc rong.");
        LogUtils.info("Tong so san pham tim thay tren trang /products: " + products.size());

        SoftAssert softAssert = new SoftAssert();
        for (int i = 0; i < products.size(); i++) {
            ProductSummary item = products.get(i);
            softAssert.assertFalse(item.getName().isEmpty(), "San pham #" + (i + 1) + " khong co ten.");
            softAssert.assertTrue(item.getPrice().startsWith("Rs."),
                    "San pham #" + (i + 1) + " (" + item.getName() + ") co gia khong hop le: " + item.getPrice());
            softAssert.assertTrue(item.isImageDisplayed(),
                    "Hinh anh san pham #" + (i + 1) + " (" + item.getName() + ") khong hien thi.");
            softAssert.assertFalse(item.getImageSrc().isEmpty(),
                    "Duong dan src anh san pham #" + (i + 1) + " (" + item.getName() + ") bi rong.");
            softAssert.assertTrue(item.isViewProductDisplayed(),
                    "Lien ket View Product #" + (i + 1) + " (" + item.getName() + ") khong hien thi.");
            softAssert.assertTrue(item.getViewProductHref().contains("/product_details/"),
                    "Href View Product #" + (i + 1) + " khong hop le: " + item.getViewProductHref());
        }
        softAssert.assertAll();
    }

    @Test(priority = 2,
            description = "Xac minh trang chi tiet san pham hien thi day du ten, category, gia, availability, condition, brand va anh")
    public void testVerifyProductDetailsPage() {
        int[] sampleIndices = {0, 1};

        for (int index : sampleIndices) {
            ProductsPage productsPage = new ProductsPage(getDriver()).open();
            Assert.assertTrue(productsPage.isAllProductsPageVisible(), "Trang ALL PRODUCTS phai hien thi.");

            ProductSummary expected = productsPage.getProductSummaryByIndex(index);
            String expectedName = expected.getName();
            String expectedPrice = expected.getPrice();
            LogUtils.info("Kiem tra chi tiet san pham #" + (index + 1) + ": " + expectedName + " (" + expectedPrice + ")");

            ProductDetailPage detailPage = productsPage.openProductDetailByIndex(index);
            Assert.assertTrue(detailPage.isProductDetailPageLoaded(), "Trang chi tiet san pham phai duoc tai.");

            Assert.assertEquals(detailPage.getProductName(), expectedName,
                    "Ten san pham tren trang chi tiet phai khop voi trang danh sach.");
            Assert.assertEquals(detailPage.getPrice(), expectedPrice,
                    "Gia san pham tren trang chi tiet phai khop voi trang danh sach.");
            Assert.assertTrue(detailPage.getCategory().startsWith("Category:"),
                    "Category phai hien thi bat dau bang 'Category:'.");
            Assert.assertTrue(detailPage.getAvailability().contains("Availability:"),
                    "Availability phai hien thi.");
            Assert.assertTrue(detailPage.getCondition().contains("Condition:"),
                    "Condition phai hien thi.");
            Assert.assertTrue(detailPage.getBrand().contains("Brand:"),
                    "Brand phai hien thi.");
            Assert.assertTrue(detailPage.isProductImageDisplayed(),
                    "Anh san pham phai hien thi tren trang chi tiet.");
            Assert.assertTrue(detailPage.isProductImageLoaded(),
                    "Anh san pham phai tai thanh cong (naturalWidth > 0).");
            Assert.assertTrue(detailPage.isQuantityInputDisplayed(),
                    "O nhap so luong (Quantity) phai hien thi.");
            Assert.assertTrue(detailPage.isAddToCartButtonDisplayed(),
                    "Nut 'Add to cart' phai hien thi.");
        }
    }
}
