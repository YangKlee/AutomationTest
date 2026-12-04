package com.BTH3.reports;

import java.nio.file.Path;
import java.util.Optional;

import org.junit.jupiter.api.extension.AfterAllCallback;
import org.junit.jupiter.api.extension.BeforeEachCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.ExtensionContext.Namespace;
import org.junit.jupiter.api.extension.ExtensionContext.Store;
import org.junit.jupiter.api.extension.TestExecutionExceptionHandler;
import org.junit.jupiter.api.extension.TestWatcher;
import org.slf4j.Logger;

import com.BTH3.base.BaseTest;
import com.BTH3.reports.TestReportManager.Status;
import com.BTH3.utils.LogUtils;
import com.BTH3.utils.ScreenshotUtils;

/**
 * JUnit 5 extension tự động chụp screenshot ngay khi test lỗi (trước khi @AfterEach đóng trình duyệt)
 * và ghi nhận kết quả vào {@link TestReportManager} để sinh báo cáo HTML.
 */
public class TestReportExtension
        implements BeforeEachCallback, TestExecutionExceptionHandler, TestWatcher, AfterAllCallback {

    private static final Logger LOG = LogUtils.getLogger(TestReportExtension.class);
    private static final Namespace NAMESPACE = Namespace.create(TestReportExtension.class);
    private static final String KEY_START_TIME = "startTimeNanos";
    private static final String KEY_SCREENSHOT_PATH = "failureScreenshotPath";

    @Override
    public void beforeEach(ExtensionContext context) {
        getStore(context).put(KEY_START_TIME, System.nanoTime());
    }

    @Override
    public void handleTestExecutionException(ExtensionContext context, Throwable throwable) throws Throwable {
        Optional<Object> instance = context.getTestInstance();
        if (instance.isPresent() && instance.get() instanceof BaseTest baseTest) {
            String methodName = context.getTestMethod()
                    .map(m -> context.getRequiredTestClass().getSimpleName() + "_" + m.getName())
                    .orElse(context.getDisplayName());
            Path screenshot = ScreenshotUtils.captureScreenshot(baseTest.getDriver(), methodName);
            if (screenshot != null) {
                getStore(context).put(KEY_SCREENSHOT_PATH, screenshot);
            }
        }
        throw throwable;
    }

    @Override
    public void testSuccessful(ExtensionContext context) {
        record(context, Status.PASSED, null);
    }

    @Override
    public void testFailed(ExtensionContext context, Throwable cause) {
        String message = cause != null ? cause.toString() : "Test failed";
        LOG.error("Test FAILED: {} - {}", context.getDisplayName(), message);
        record(context, Status.FAILED, message);
    }

    @Override
    public void testAborted(ExtensionContext context, Throwable cause) {
        String message = cause != null ? cause.toString() : "Test aborted";
        record(context, Status.ABORTED, message);
    }

    @Override
    public void testDisabled(ExtensionContext context, Optional<String> reason) {
        record(context, Status.SKIPPED, reason.orElse("Disabled"));
    }

    @Override
    public void afterAll(ExtensionContext context) {
        TestReportManager.generateHtmlReport();
    }

    private void record(ExtensionContext context, Status status, String message) {
        Store store = getStore(context);
        Long startNanos = store.get(KEY_START_TIME, Long.class);
        long durationMs = startNanos != null ? (System.nanoTime() - startNanos) / 1_000_000L : 0L;
        Path screenshot = store.get(KEY_SCREENSHOT_PATH, Path.class);
        String className = context.getTestClass().map(Class::getSimpleName).orElse("UnknownClass");
        String testName = context.getDisplayName();

        TestReportManager.recordResult(className, testName, status, durationMs, message, screenshot);
    }

    private Store getStore(ExtensionContext context) {
        return context.getStore(NAMESPACE);
    }
}
