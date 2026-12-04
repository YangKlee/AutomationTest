package com.bth5.reports;

import java.nio.file.Path;

import org.openqa.selenium.WebDriver;
import org.testng.ISuite;
import org.testng.ISuiteListener;
import org.testng.ITestListener;
import org.testng.ITestResult;

import com.bth5.base.DriverManager;
import com.bth5.reports.HtmlReportManager.Status;
import com.bth5.reports.HtmlReportManager.TestResultEntry;
import com.bth5.utils.ConfigReader;
import com.bth5.utils.LogUtils;
import com.bth5.utils.ScreenshotUtils;

/**
 * TestNG Listener ghi log, chụp screenshot khi test fail và xuất báo cáo HTML.
 */
public class TestReportListener implements ISuiteListener, ITestListener {

    @Override
    public void onStart(ISuite suite) {
        String suiteName = suite.getName();
        HtmlReportManager.reset(suiteName);
        LogUtils.info("Bắt đầu chạy suite: " + suiteName);
    }

    @Override
    public void onTestStart(ITestResult result) {
        LogUtils.info("Bắt đầu test: " + result.getTestClass().getName() + "." + result.getMethod().getMethodName());
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        recordResult(result, Status.PASS, null, null);
        LogUtils.info("PASS: " + result.getMethod().getMethodName());
    }

    @Override
    public void onTestFailure(ITestResult result) {
        String methodName = result.getMethod().getMethodName();
        Throwable error = result.getThrowable();
        LogUtils.error("FAIL: " + methodName, error);

        String relativeScreenshot = null;
        WebDriver driver = DriverManager.getDriver();
        if (driver != null) {
            String fullPath = ScreenshotUtils.captureScreenshot(driver, methodName);
            if (fullPath != null) {
                Path reportsDir = Path.of(ConfigReader.getReportsDir()).toAbsolutePath().normalize();
                Path screenshotPath = Path.of(fullPath).toAbsolutePath().normalize();
                relativeScreenshot = reportsDir.relativize(screenshotPath).toString().replace('\\', '/');
            }
        }

        String message = error != null ? error.getMessage() : "Test failed";
        recordResult(result, Status.FAIL, message, relativeScreenshot);
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        String message = result.getThrowable() != null ? result.getThrowable().getMessage() : "Test skipped";
        recordResult(result, Status.SKIP, message, null);
        LogUtils.warn("SKIP: " + result.getMethod().getMethodName() + " - " + message);
    }

    @Override
    public void onFinish(ISuite suite) {
        Path reportPath = HtmlReportManager.generateReport();
        LogUtils.info("Hoàn tất suite: " + suite.getName() + ". Báo cáo HTML: " + reportPath.toAbsolutePath());
    }

    private void recordResult(ITestResult result, Status status, String errorMessage, String screenshotRelativePath) {
        long durationMs = Math.max(0L, result.getEndMillis() - result.getStartMillis());
        String suiteName = result.getTestContext().getSuite().getName();
        String testName = result.getTestContext().getName();
        String className = result.getTestClass().getName();
        String methodName = result.getMethod().getMethodName();

        HtmlReportManager.addResult(new TestResultEntry(
            suiteName,
            testName,
            className,
            methodName,
            status,
            durationMs,
            errorMessage,
            screenshotRelativePath
        ));
    }
}
