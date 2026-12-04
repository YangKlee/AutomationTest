package tests;

import java.util.List;

import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import base.BaseTest;
import pages.ProductsPage;
import pages.ProductsPage.ProductSummary;
import utils.LogUtils;
import utils.SearchData;
import utils.TestDataUtils;

/**
 * Kiem thu chuc nang tim kiem san pham (du lieu lay tu .csv va .xls).
 */
public class ProductSearchTest extends BaseTest {

    @DataProvider(name = "searchCsvData")
    public Object[][] searchCsvData() {
        return TestDataUtils.getSearchDataFromCsv();
    }

    @DataProvider(name = "searchExcelData")
    public Object[][] searchExcelData() {
        return TestDataUtils.getSearchDataFromExcel("SearchProducts");
    }

    private void executeSearchScenario(SearchData data) {
        LogUtils.info("Chay test tim kiem san pham: " + data);
        ProductsPage productsPage = new ProductsPage(getDriver()).open();
        Assert.assertTrue(productsPage.isAllProductsPageVisible(), "Trang ALL PRODUCTS phai hien thi.");
        Assert.assertTrue(productsPage.isSearchInputVisible(), "O tim kiem san pham phai hien thi.");

        ProductsPage resultsPage = productsPage.searchProduct(data.getKeyword());
        Assert.assertTrue(resultsPage.isSearchedProductsPageVisible(),
                "Tieu de 'SEARCHED PRODUCTS' phai hien thi sau khi tim kiem.");
        Assert.assertTrue(resultsPage.getCurrentUrl().contains("search="),
                "URL sau tim kiem phai chua tham so 'search='.");

        List<ProductSummary> results = resultsPage.getAllProductSummaries();
        LogUtils.info("Tu khoa '" + data.getKeyword() + "' tra ve " + results.size() + " san pham.");

        if (data.isExpectResults()) {
            Assert.assertTrue(results.size() > 0,
                    "Phai tim thay it nhat 1 san pham voi tu khoa: " + data.getKeyword());

            String expectedMatchLower = data.getExpectedMatchText().toLowerCase();
            boolean hasExpectedMatch = expectedMatchLower.isEmpty();

            for (int i = 0; i < results.size(); i++) {
                ProductSummary item = results.get(i);
                Assert.assertFalse(item.getName().isEmpty(),
                        "Ket qua tim kiem #" + (i + 1) + " khong co ten.");
                Assert.assertTrue(item.getPrice().startsWith("Rs."),
                        "Ket qua tim kiem #" + (i + 1) + " (" + item.getName()
                                + ") co gia khong hop le: " + item.getPrice());
                Assert.assertTrue(item.isImageDisplayed(),
                        "Anh ket qua tim kiem #" + (i + 1) + " (" + item.getName() + ") khong hien thi.");

                if (!expectedMatchLower.isEmpty() && item.getName().toLowerCase().contains(expectedMatchLower)) {
                    hasExpectedMatch = true;
                }
            }

            Assert.assertTrue(hasExpectedMatch,
                    "Khong co san pham nao trong ket qua tim kiem chua chuoi ky vong: "
                            + data.getExpectedMatchText());
        } else {
            Assert.assertEquals(results.size(), 0,
                    "Voi tu khoa khong ton tai '" + data.getKeyword() + "', danh sach ket qua phai rong.");
        }
    }

    @Test(priority = 1, dataProvider = "searchCsvData",
            description = "Kiem thu tim kiem san pham voi du lieu tu file .csv")
    public void testSearchProductFromCsv(SearchData data) {
        executeSearchScenario(data);
    }

    @Test(priority = 2, dataProvider = "searchExcelData",
            description = "Kiem thu tim kiem san pham voi du lieu tu file .xls")
    public void testSearchProductFromExcel(SearchData data) {
        executeSearchScenario(data);
    }
}
