package com.bth5.tests;

import java.util.List;

import org.testng.TestNG;

import com.bth5.utils.LogUtils;

/**
 * Runner chạy file cấu hình TestNG XML trực tiếp từ Java Application.
 */
public final class MultiSuiteRunner {

    private static final String DEFAULT_SUITE_FILE = "Testng.xml";

    private MultiSuiteRunner() {
    }

    public static void runSuites(String suiteFile) {
        String targetSuite = (suiteFile == null || suiteFile.isBlank()) ? DEFAULT_SUITE_FILE : suiteFile;
        LogUtils.info("Bắt đầu chạy TestNG suite từ file: " + targetSuite);

        TestNG testng = new TestNG();
        testng.setTestSuites(List.of(targetSuite));
        testng.run();

        LogUtils.info("Hoàn tất chạy TestNG suite: " + targetSuite);
    }

    public static void main(String[] args) {
        String suiteFile = (args != null && args.length > 0) ? args[0] : DEFAULT_SUITE_FILE;
        runSuites(suiteFile);
    }
}
