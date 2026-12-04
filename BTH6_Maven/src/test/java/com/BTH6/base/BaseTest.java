package com.BTH6.base;

import java.time.Duration;

import org.openqa.selenium.PageLoadStrategy;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Listeners;
import org.testng.annotations.Optional;
import org.testng.annotations.Parameters;

import com.BTH6.reports.TestListener;
import com.BTH6.utils.ConfigReader;
import com.BTH6.utils.LogUtils;

/**
 * Superclass cho tất cả Test classes.
 * Quản lý vòng đời WebDriver (ThreadLocal) theo cấu hình trong config.properties hoặc tham số TestNG/CLI.
 */
@Listeners(TestListener.class)
public abstract class BaseTest {

    private static final ThreadLocal<WebDriver> DRIVER_THREAD_LOCAL = new ThreadLocal<>();

    public WebDriver getDriver() {
        return DRIVER_THREAD_LOCAL.get();
    }

    private String resolveBrowser(String testNgBrowser) {
        String systemBrowser = System.getProperty("browser");
        if (systemBrowser != null && !systemBrowser.trim().isEmpty()) {
            return systemBrowser.trim();
        }
        if (testNgBrowser != null && !testNgBrowser.trim().isEmpty()) {
            return testNgBrowser.trim();
        }
        return ConfigReader.getBrowser();
    }

    private WebDriver createDriver(String browserType) {
        boolean headless = ConfigReader.isHeadless();
        String normalized = (browserType == null || browserType.trim().isEmpty())
                ? "chrome"
                : browserType.trim().toLowerCase();

        WebDriver webDriver;
        switch (normalized) {
            case "firefox":
                FirefoxOptions firefoxOptions = new FirefoxOptions();
                firefoxOptions.setPageLoadStrategy(PageLoadStrategy.EAGER);
                if (headless) {
                    firefoxOptions.addArguments("-headless");
                }
                webDriver = new FirefoxDriver(firefoxOptions);
                break;

            case "edge":
                EdgeOptions edgeOptions = new EdgeOptions();
                edgeOptions.setPageLoadStrategy(PageLoadStrategy.EAGER);
                edgeOptions.addArguments("--remote-allow-origins=*");
                if (headless) {
                    edgeOptions.addArguments("--headless=new", "--window-size=1920,1080");
                }
                webDriver = new EdgeDriver(edgeOptions);
                break;

            case "chrome":
            default:
                if (!"chrome".equals(normalized)) {
                    LogUtils.warn("Browser '" + browserType + "' không được hỗ trợ, mặc định chạy Chrome.");
                }
                ChromeOptions chromeOptions = new ChromeOptions();
                chromeOptions.setPageLoadStrategy(PageLoadStrategy.EAGER);
                chromeOptions.addArguments("--disable-notifications", "--remote-allow-origins=*");
                if (headless) {
                    chromeOptions.addArguments("--headless=new", "--window-size=1920,1080");
                }
                webDriver = new ChromeDriver(chromeOptions);
                break;
        }

        if (!headless) {
            webDriver.manage().window().maximize();
        }
        webDriver.manage().timeouts().implicitlyWait(Duration.ofSeconds(ConfigReader.getImplicitWait()));
        webDriver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(ConfigReader.getPageLoadTimeout()));
        return webDriver;
    }

    @Parameters({"browserType", "appUrl"})
    @BeforeClass(alwaysRun = true)
    public void setUp(@Optional("") String browserType, @Optional("") String appUrl) {
        String resolvedBrowser = resolveBrowser(browserType);
        LogUtils.info("Khởi tạo WebDriver (" + resolvedBrowser + ", headless=" + ConfigReader.isHeadless()
                + ") cho " + getClass().getSimpleName());
        WebDriver webDriver = createDriver(resolvedBrowser);
        DRIVER_THREAD_LOCAL.set(webDriver);

        if (appUrl != null && !appUrl.trim().isEmpty()) {
            webDriver.get(appUrl.trim());
        }
    }

    @AfterClass(alwaysRun = true)
    public void tearDown() {
        WebDriver webDriver = DRIVER_THREAD_LOCAL.get();
        if (webDriver != null) {
            try {
                webDriver.quit();
                LogUtils.info("Đã đóng trình duyệt cho " + getClass().getSimpleName());
            } catch (Exception e) {
                LogUtils.error("Lỗi khi đóng trình duyệt: " + e.getMessage());
            } finally {
                DRIVER_THREAD_LOCAL.remove();
            }
        }
    }
}
