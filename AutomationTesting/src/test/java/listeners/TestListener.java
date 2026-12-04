package listeners;

import java.nio.file.Path;

import org.openqa.selenium.WebDriver;
import org.testng.ISuite;
import org.testng.ISuiteListener;
import org.testng.ITestListener;
import org.testng.ITestResult;

import base.BaseTest;
import utils.LogUtils;
import utils.ReportManager;
import utils.ScreenshotUtils;

/**
 * TestNG Listener ghi log vong doi kiem thu, chup anh man hinh khi Test fail va xuat bao cao HTML.
 */
public class TestListener implements ITestListener, ISuiteListener {

    @Override
    public void onStart(ISuite suite) {
        ReportManager.clearRecords();
        LogUtils.info("========== BAT DAU SUITE: " + suite.getName() + " ==========");
    }

    @Override
    public void onFinish(ISuite suite) {
        Path report = ReportManager.generateHtmlReport();
        LogUtils.info("========== KET THUC SUITE: " + suite.getName()
                + " | Bao cao HTML: " + report.toAbsolutePath() + " ==========");
    }

    @Override
    public void onTestStart(ITestResult result) {
        String className = result.getTestClass().getRealClass().getSimpleName();
        String methodName = result.getMethod().getMethodName();
        LogUtils.info("--- Bat dau test: " + className + "." + methodName + " ---");
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        String methodName = result.getMethod().getMethodName();
        LogUtils.info("PASSED: " + methodName);
        ReportManager.recordResult(result, "PASS", "");
    }

    @Override
    public void onTestFailure(ITestResult result) {
        String methodName = result.getMethod().getMethodName();
        String screenshotPath = (String) result.getAttribute("screenshotPath");
        if (screenshotPath == null || screenshotPath.isEmpty()) {
            WebDriver driver = BaseTest.getDriver();
            if (driver != null) {
                screenshotPath = ScreenshotUtils.captureScreenshot(driver, methodName);
                result.setAttribute("screenshotPath", screenshotPath);
            } else {
                screenshotPath = "";
            }
        }
        String errorMsg = result.getThrowable() != null ? result.getThrowable().getMessage() : "Unknown error";
        LogUtils.error("FAILED: " + methodName + " | Nguyen nhan: " + errorMsg);
        ReportManager.recordResult(result, "FAIL", screenshotPath);
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        String methodName = result.getMethod().getMethodName();
        LogUtils.warn("SKIPPED: " + methodName);
        ReportManager.recordResult(result, "SKIP", "");
    }
}
