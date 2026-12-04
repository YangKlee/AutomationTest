package com.BTH6.reports;

import java.nio.file.Path;

import org.openqa.selenium.WebDriver;
import org.testng.ISuite;
import org.testng.ISuiteListener;
import org.testng.ITestListener;
import org.testng.ITestResult;

import com.BTH6.base.BaseTest;
import com.BTH6.utils.ConfigReader;
import com.BTH6.utils.LogUtils;
import com.BTH6.utils.ScreenshotUtils;

/**
 * TestNG Listener tự động ghi log vòng đời test, chụp screenshot khi test fail
 * và sinh báo cáo HTML khi kết thúc suite.
 */
public class TestListener implements ISuiteListener, ITestListener {

    @Override
    public void onStart(ISuite suite) {
        String suiteBrowser = suite.getXmlSuite() != null ? suite.getXmlSuite().getParameter("browserType") : null;
        String effectiveBrowser = System.getProperty("browser");
        if (effectiveBrowser == null || effectiveBrowser.trim().isEmpty()) {
            effectiveBrowser = (suiteBrowser != null && !suiteBrowser.trim().isEmpty())
                    ? suiteBrowser.trim()
                    : ConfigReader.getBrowser();
        }
        ReportManager.initSuite(suite.getName(), effectiveBrowser);
        LogUtils.info("Bắt đầu Suite: " + suite.getName() + " | Browser: " + effectiveBrowser
                + " | Headless: " + ConfigReader.isHeadless());
    }

    @Override
    public void onTestStart(ITestResult result) {
        String className = result.getTestClass().getRealClass().getSimpleName();
        String methodName = result.getMethod().getMethodName();
        ReportManager.startTest(className, methodName);
        LogUtils.info("----- Bắt đầu Test: " + className + "." + methodName + " -----");
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        long durationMs = result.getEndMillis() - result.getStartMillis();
        String methodName = result.getMethod().getMethodName();
        LogUtils.info("PASSED: " + methodName + " (" + durationMs + " ms)");
        ReportManager.endTest("PASSED", durationMs, null, null);
    }

    @Override
    public void onTestFailure(ITestResult result) {
        long durationMs = result.getEndMillis() - result.getStartMillis();
        String methodName = result.getMethod().getMethodName();
        Throwable throwable = result.getThrowable();

        String screenshotPath = null;
        Object instance = result.getInstance();
        if (instance instanceof BaseTest baseTest) {
            WebDriver driver = baseTest.getDriver();
            if (driver != null) {
                screenshotPath = ScreenshotUtils.captureScreenshot(driver, methodName);
            }
        }

        LogUtils.error("FAILED: " + methodName + " (" + durationMs + " ms)", throwable);
        if (screenshotPath != null) {
            LogUtils.info("Đã lưu screenshot lỗi tại: " + ConfigReader.getReportsDir() + "/" + screenshotPath);
        }
        ReportManager.endTest("FAILED", durationMs, throwable, screenshotPath);
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        long durationMs = result.getEndMillis() - result.getStartMillis();
        String methodName = result.getMethod().getMethodName();
        LogUtils.warn("SKIPPED: " + methodName);
        ReportManager.endTest("SKIPPED", durationMs, result.getThrowable(), null);
    }

    @Override
    public void onFinish(ISuite suite) {
        Path reportPath = ReportManager.flushReport();
        LogUtils.info("Hoàn tất Suite: " + suite.getName() + " | Báo cáo HTML: " + reportPath.toAbsolutePath());
    }
}
