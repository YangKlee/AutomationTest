package base;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;
import java.util.Comparator;
import java.util.stream.Stream;

import org.openqa.selenium.PageLoadStrategy;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeDriverService;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeDriverService;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.firefox.GeckoDriverService;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Listeners;
import org.testng.annotations.Optional;
import org.testng.annotations.Parameters;

import listeners.TestListener;
import utils.ConfigReader;
import utils.LogUtils;
import utils.ScreenshotUtils;

/**
 * Lop co so cho tat ca Test classes.
 * Quan ly vong doi WebDriver theo ThreadLocal cho moi test method (@BeforeMethod / @AfterMethod),
 * ho tro chay song song qua testng.xml va chup anh man hinh khi test gap loi.
 */
@Listeners(TestListener.class)
public abstract class BaseTest {

    private static final ThreadLocal<WebDriver> DRIVER_THREAD_LOCAL = new ThreadLocal<>();

    public static WebDriver getDriver() {
        return DRIVER_THREAD_LOCAL.get();
    }

    @Parameters({"browser"})
    @BeforeMethod(alwaysRun = true)
    public void setUp(@Optional("") String browser) {
        WebDriver webDriver = createStandaloneDriver(browser);
        DRIVER_THREAD_LOCAL.set(webDriver);
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown(ITestResult result) {
        WebDriver webDriver = DRIVER_THREAD_LOCAL.get();
        if (webDriver != null) {
            try {
                if (result != null && result.getStatus() == ITestResult.FAILURE
                        && result.getAttribute("screenshotPath") == null) {
                    String path = ScreenshotUtils.captureScreenshot(webDriver, result.getMethod().getMethodName());
                    result.setAttribute("screenshotPath", path);
                }
            } finally {
                quitQuietly(webDriver);
                DRIVER_THREAD_LOCAL.remove();
            }
        }
    }

    protected WebDriver createStandaloneDriver(String browserOverride) {
        String browser = resolveBrowser(browserOverride);
        boolean headless = ConfigReader.isHeadless();
        LogUtils.info("Khoi tao WebDriver (" + browser + ", headless=" + headless + ") cho "
                + getClass().getSimpleName());

        WebDriver webDriver = instantiateDriver(browser, headless);
        if (!headless) {
            webDriver.manage().window().maximize();
        }
        webDriver.manage().timeouts().implicitlyWait(Duration.ofSeconds(ConfigReader.getImplicitWait()));
        webDriver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(ConfigReader.getPageLoadTimeout()));
        return webDriver;
    }

    protected void quitQuietly(WebDriver webDriver) {
        if (webDriver != null) {
            try {
                webDriver.quit();
            } catch (Exception e) {
                LogUtils.warn("Loi khi dong WebDriver: " + e.getMessage());
            }
        }
    }

    private String resolveBrowser(String browserOverride) {
        String sysBrowser = System.getProperty("browser");
        if (sysBrowser != null && !sysBrowser.trim().isEmpty()) {
            return sysBrowser.trim().toLowerCase();
        }
        if (browserOverride != null && !browserOverride.trim().isEmpty()) {
            return browserOverride.trim().toLowerCase();
        }
        return ConfigReader.getBrowser().toLowerCase();
    }

    private WebDriver instantiateDriver(String browser, boolean headless) {
        switch (browser) {
            case "firefox":
                return createFirefoxDriver(headless);
            case "edge":
                return createEdgeDriver(headless);
            case "chrome":
            default:
                if (!"chrome".equals(browser)) {
                    LogUtils.warn("Trinh duyet '" + browser + "' khong duoc ho tro, chuyen ve Chrome mac dinh.");
                }
                return createChromeDriver(headless);
        }
    }

    private WebDriver createChromeDriver(boolean headless) {
        ChromeOptions options = new ChromeOptions();
        options.setPageLoadStrategy(PageLoadStrategy.EAGER);
        options.addArguments(
                "--disable-notifications",
                "--disable-popup-blocking",
                "--remote-allow-origins=*",
                "--window-size=1920,1080"
        );
        if (headless) {
            options.addArguments("--headless=new");
        }

        if (hasSystemDriverProperty("webdriver.chrome.driver")) {
            return new ChromeDriver(options);
        }
        java.util.Optional<Path> cached = findLatestCachedDriver("chromedriver", "chromedriver.exe");
        if (cached.isPresent()) {
            LogUtils.info("Su dung ChromeDriver da cache: " + cached.get());
            ChromeDriverService service = new ChromeDriverService.Builder()
                    .usingDriverExecutable(cached.get().toFile())
                    .build();
            return new ChromeDriver(service, options);
        }
        return new ChromeDriver(options);
    }

    private WebDriver createEdgeDriver(boolean headless) {
        EdgeOptions options = new EdgeOptions();
        options.setPageLoadStrategy(PageLoadStrategy.EAGER);
        options.addArguments(
                "--disable-notifications",
                "--disable-popup-blocking",
                "--remote-allow-origins=*",
                "--window-size=1920,1080"
        );
        if (headless) {
            options.addArguments("--headless=new");
        }

        if (hasSystemDriverProperty("webdriver.edge.driver")) {
            return new EdgeDriver(options);
        }
        java.util.Optional<Path> cached = findLatestCachedDriver("msedgedriver", "msedgedriver.exe");
        if (cached.isPresent()) {
            LogUtils.info("Su dung EdgeDriver da cache: " + cached.get());
            EdgeDriverService service = new EdgeDriverService.Builder()
                    .usingDriverExecutable(cached.get().toFile())
                    .build();
            return new EdgeDriver(service, options);
        }
        return new EdgeDriver(options);
    }

    private WebDriver createFirefoxDriver(boolean headless) {
        FirefoxOptions options = new FirefoxOptions();
        options.setPageLoadStrategy(PageLoadStrategy.EAGER);
        if (headless) {
            options.addArguments("-headless", "--width=1920", "--height=1080");
        }

        if (hasSystemDriverProperty("webdriver.gecko.driver")) {
            return new FirefoxDriver(options);
        }
        java.util.Optional<Path> cached = findLatestCachedDriver("geckodriver", "geckodriver.exe");
        if (cached.isPresent()) {
            LogUtils.info("Su dung GeckoDriver da cache: " + cached.get());
            GeckoDriverService service = new GeckoDriverService.Builder()
                    .usingDriverExecutable(cached.get().toFile())
                    .build();
            return new FirefoxDriver(service, options);
        }
        return new FirefoxDriver(options);
    }

    private boolean hasSystemDriverProperty(String propertyName) {
        String value = System.getProperty(propertyName);
        return value != null && !value.trim().isEmpty();
    }

    private java.util.Optional<Path> findLatestCachedDriver(String driverFolder, String exeName) {
        String userHome = System.getProperty("user.home");
        if (userHome == null || userHome.isEmpty()) {
            return java.util.Optional.empty();
        }
        Path baseDir = Paths.get(userHome, ".cache", "selenium", driverFolder, "win64");
        if (!Files.isDirectory(baseDir)) {
            return java.util.Optional.empty();
        }
        try (Stream<Path> dirs = Files.list(baseDir)) {
            return dirs.filter(Files::isDirectory)
                    .filter(dir -> Files.isRegularFile(dir.resolve(exeName)))
                    .max(Comparator.comparing(dir -> dir.getFileName().toString(), BaseTest::compareVersions))
                    .map(dir -> dir.resolve(exeName));
        } catch (IOException e) {
            return java.util.Optional.empty();
        }
    }

    private static int compareVersions(String v1, String v2) {
        String[] p1 = v1.split("\\.");
        String[] p2 = v2.split("\\.");
        int maxLen = Math.max(p1.length, p2.length);
        for (int i = 0; i < maxLen; i++) {
            int n1 = i < p1.length ? parseIntSafe(p1[i]) : 0;
            int n2 = i < p2.length ? parseIntSafe(p2[i]) : 0;
            if (n1 != n2) {
                return Integer.compare(n1, n2);
            }
        }
        return v1.compareTo(v2);
    }

    private static int parseIntSafe(String part) {
        try {
            return Integer.parseInt(part.replaceAll("[^0-9]", ""));
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
