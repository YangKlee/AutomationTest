package com.bth5.tests;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.testng.Assert;
import org.testng.annotations.Test;

import com.bth5.base.WebDriverFactory;
import com.bth5.reports.HtmlReportManager;
import com.bth5.reports.HtmlReportManager.Status;
import com.bth5.reports.HtmlReportManager.TestResultEntry;
import com.bth5.utils.ConfigReader;
import com.bth5.utils.TestDataReader;
import com.bth5.utils.TestDataReader.SearchTestData;

/**
 * Kiểm thử nhanh các tầng config, testdata, factory và report (không mở trình duyệt).
 */
public class FrameworkSanityTest {

    @Test
    public void testConfigReaderLoadsProperties() {
        Assert.assertEquals(ConfigReader.getBrowser(), "chrome");
        Assert.assertEquals(ConfigReader.getImplicitWait(), 10);
        Assert.assertEquals(ConfigReader.getExplicitWait(), 10);
        Assert.assertEquals(ConfigReader.getPageLoadTimeout(), 30);
        Assert.assertEquals(ConfigReader.getGoogleUrl(), "https://www.google.com");
        Assert.assertEquals(ConfigReader.getFlipkartUrl(), "https://www.flipkart.com");
        Assert.assertEquals(ConfigReader.getSnapdealUrl(), "https://www.snapdeal.com");
        Assert.assertEquals(ConfigReader.getReportsDir(), "reports");
        Assert.assertEquals(ConfigReader.getScreenshotsDir(), "reports/screenshots");
        Assert.assertEquals(ConfigReader.getLogsDir(), "reports/logs");
    }

    @Test
    public void testTestDataReaderLoadsCsv() {
        List<SearchTestData> all = TestDataReader.getAllSearchData();
        Assert.assertEquals(all.size(), 3);
        Assert.assertEquals(TestDataReader.getSearchKeyword("google"), "Facebook");
        Assert.assertEquals(TestDataReader.getSearchKeyword("flipkart"), "laptop");
        Assert.assertEquals(TestDataReader.getSearchKeyword("snapdeal"), "watch");

        Assert.assertThrows(IllegalArgumentException.class, () -> TestDataReader.getSearchData("unknown_site"));
    }

    @Test
    public void testWebDriverFactoryRejectsInvalidBrowser() {
        Assert.assertThrows(IllegalArgumentException.class, () -> WebDriverFactory.createDriver(null));
        Assert.assertThrows(IllegalArgumentException.class, () -> WebDriverFactory.createDriver("   "));
        Assert.assertThrows(IllegalArgumentException.class, () -> WebDriverFactory.createDriver("safari_invalid"));
    }

    @Test
    public void testHtmlReportManagerGeneratesReport() throws IOException {
        Path tempReport = Files.createTempFile("bth5-sanity-report-", ".html");
        try {
            List<TestResultEntry> entries = List.of(
                new TestResultEntry("Sanity Suite", "Unit Test", "SampleClass", "passCase", Status.PASS, 15, null, null),
                new TestResultEntry("Sanity Suite", "Unit Test", "SampleClass", "failCase", Status.FAIL, 20, "Assertion failed", "screenshots/sample.png")
            );
            HtmlReportManager.writeReport(tempReport, "Sanity Verification Report", entries);

            Assert.assertTrue(Files.exists(tempReport), "File HTML report phải được tạo!");
            String html = Files.readString(tempReport, StandardCharsets.UTF_8);
            Assert.assertTrue(html.contains("Sanity Verification Report"));
            Assert.assertTrue(html.contains("passCase"));
            Assert.assertTrue(html.contains("failCase"));
            Assert.assertTrue(html.contains("PASS"));
            Assert.assertTrue(html.contains("FAIL"));
        } finally {
            Files.deleteIfExists(tempReport);
        }
    }
}
