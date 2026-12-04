package com.bth5.base;

import org.openqa.selenium.WebDriver;

/**
 * Quản lý WebDriver theo từng luồng chạy bằng ThreadLocal.
 */
public final class DriverManager {

    private static final ThreadLocal<WebDriver> DRIVER_HOLDER = new ThreadLocal<>();

    private DriverManager() {
    }

    public static WebDriver getDriver() {
        return DRIVER_HOLDER.get();
    }

    public static void setDriver(WebDriver driver) {
        DRIVER_HOLDER.set(driver);
    }

    public static void quitDriver() {
        WebDriver driver = DRIVER_HOLDER.get();
        if (driver != null) {
            try {
                driver.quit();
            } finally {
                DRIVER_HOLDER.remove();
            }
        }
    }
}
