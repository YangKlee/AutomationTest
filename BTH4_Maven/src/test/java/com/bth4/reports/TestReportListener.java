package com.bth4.reports;

import java.nio.file.Path;

import org.testng.ISuite;
import org.testng.ISuiteListener;
import org.testng.ITestListener;
import org.testng.ITestResult;

import com.bth4.base.BaseTest;
import com.bth4.utils.LogUtil;
import com.bth4.utils.ScreenshotUtil;

/**
 * TestNG suite and test listener that logs execution progress, captures screenshots
 * on failure before WebDriver tearDown, and writes the HTML test report.
 */
public class TestReportListener implements ITestListener, ISuiteListener {

    @Override
    public void onStart(ISuite suite) {
        ReportManager.reset();
        LogUtil.info("=== Starting Test Suite: " + suite.getName() + " ===");
    }

    @Override
    public void onFinish(ISuite suite) {
        Path reportPath = ReportManager.generateHtmlReport(suite.getName());
        LogUtil.info("=== Finished Test Suite: " + suite.getName() + " | Report: " + reportPath + " ===");
    }

    @Override
    public void onTestStart(ITestResult result) {
        LogUtil.info("START: " + formatTestName(result));
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        long duration = result.getEndMillis() - result.getStartMillis();
        LogUtil.info("PASS: " + formatTestName(result) + " (" + duration + " ms)");
        ReportManager.addRecord(
                result.getTestClass().getName(),
                result.getMethod().getMethodName(),
                result.getMethod().getDescription(),
                "PASSED",
                duration,
                "",
                null);
    }

    @Override
    public void onTestFailure(ITestResult result) {
        long duration = result.getEndMillis() - result.getStartMillis();
        String screenshotPath = ScreenshotUtil.captureScreenshot(
                BaseTest.getCurrentDriver(),
                result.getMethod().getMethodName());

        Throwable throwable = result.getThrowable();
        String errorMessage = throwable != null ? throwable.toString() : "Assertion/execution failed";
        LogUtil.error("FAIL: " + formatTestName(result) + " (" + duration + " ms) -> " + errorMessage);

        ReportManager.addRecord(
                result.getTestClass().getName(),
                result.getMethod().getMethodName(),
                result.getMethod().getDescription(),
                "FAILED",
                duration,
                errorMessage,
                screenshotPath);
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        long duration = result.getEndMillis() - result.getStartMillis();
        Throwable throwable = result.getThrowable();
        String reason = throwable != null ? throwable.getMessage() : "Test skipped";
        LogUtil.warn("SKIP: " + formatTestName(result) + " -> " + reason);

        ReportManager.addRecord(
                result.getTestClass().getName(),
                result.getMethod().getMethodName(),
                result.getMethod().getDescription(),
                "SKIPPED",
                duration,
                reason,
                null);
    }

    private String formatTestName(ITestResult result) {
        return result.getTestClass().getRealClass().getSimpleName() + "." + result.getMethod().getMethodName();
    }
}
