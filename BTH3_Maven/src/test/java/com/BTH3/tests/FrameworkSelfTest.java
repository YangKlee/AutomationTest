package com.BTH3.tests;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.BTH3.reports.TestReportManager;
import com.BTH3.reports.TestReportManager.Status;
import com.BTH3.utils.ConfigReader;
import com.BTH3.utils.TestDataReader;

/**
 * Unit test offline xác minh tầng config, testdata UTF-8 và sinh báo cáo HTML.
 */
@Tag("unit")
class FrameworkSelfTest {

    @Test
    void testConfigReaderDefaultsAndSystemPropertyOverride() {
        assertEquals("chrome", ConfigReader.getBrowser());
        assertEquals(15, ConfigReader.getExplicitWaitSeconds());
        assertEquals(45, ConfigReader.getPageLoadTimeoutSeconds());
        assertTrue(ConfigReader.getUrl("url.orangehrm").startsWith("https://"));

        System.setProperty("browser", "firefox");
        System.setProperty("headless", "true");
        try {
            assertEquals("firefox", ConfigReader.getBrowser());
            assertTrue(ConfigReader.isHeadless());
        } finally {
            System.clearProperty("browser");
            System.clearProperty("headless");
        }
    }

    @Test
    void testDataReaderPreservesUtf8VietnameseText() {
        assertEquals("Quy Nhơn", TestDataReader.getString("googlesearch.properties", "search.vietnamese.keyword"));
        assertEquals("Admin", TestDataReader.getString("orangehrm.properties", "orangehrm.username"));
        assertEquals(3, TestDataReader.getInt("formcontrols.properties", "fruits.minOptions"));
    }

    @Test
    void testReportManagerGeneratesEscapedHtmlReport(@TempDir Path tempDir) throws IOException {
        TestReportManager.reset();
        try {
            Path fakeScreenshot = tempDir.resolve("screenshots/sample_fail.png");
            Files.createDirectories(fakeScreenshot.getParent());
            Files.write(fakeScreenshot, new byte[] { 1, 2, 3 });

            TestReportManager.recordResult("SampleTest", "passCase", Status.PASSED, 120L, null, null);
            TestReportManager.recordResult(
                    "SampleTest",
                    "failCase",
                    Status.FAILED,
                    340L,
                    "Expected <OK> & \"200\"",
                    fakeScreenshot);

            Path outputHtml = tempDir.resolve("test-report.html");
            TestReportManager.generateHtmlReport(outputHtml);

            assertTrue(Files.exists(outputHtml), "File HTML report phải được tạo");
            String html = Files.readString(outputHtml, StandardCharsets.UTF_8);
            assertTrue(html.contains("passCase"));
            assertTrue(html.contains("failCase"));
            assertTrue(html.contains("Expected &lt;OK&gt; &amp; &quot;200&quot;"));
            assertTrue(html.contains("screenshots/sample_fail.png"));
            assertFalse(html.contains("<OK>"));
        } finally {
            TestReportManager.reset();
        }
    }
}
