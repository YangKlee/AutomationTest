package base;

import java.net.URI;
import java.time.Duration;
import java.util.List;
import java.util.Objects;

import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedCondition;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import pages.AccountStatusPage;
import pages.HomePage;
import pages.LoginPage;
import pages.ProductsPage;
import utils.ConfigReader;
import utils.LogUtils;

/**
 * Lop co so cho tat ca Page Object trong mo hinh POM.
 * Dong goi cac thao tac Explicit Wait, click, inputText, xu ly quang cao va dieu huong Header dung chung.
 */
public abstract class BasePage {

    private static final String HIDE_ADS_SCRIPT =
            "document.querySelectorAll("
            + "'ins.adsbygoogle, .google-auto-placed, iframe[id^=\"aswift_\"], "
            + "iframe[id^=\"google_ads\"], .grippy-host, div.google-anno-skip, "
            + "div.google-anno-sc, #ad_position_box'"
            + ").forEach(function(el) {"
            + "  el.style.setProperty('display', 'none', 'important');"
            + "  el.style.setProperty('visibility', 'hidden', 'important');"
            + "  el.style.setProperty('pointer-events', 'none', 'important');"
            + "});";

    private static final String CLEAN_TEXT_SCRIPT =
            "var clone = arguments[0].cloneNode(true);"
            + "clone.querySelectorAll('.google-anno-skip, .google-anno-sc, script, style')"
            + ".forEach(function(n) { n.remove(); });"
            + "return (clone.textContent || '').replace(/\\s+/g, ' ').trim();";

    // Header locators dung chung tren moi trang
    protected static final By HEADER_NAV_CONTAINER = By.cssSelector("header .header-middle .shop-menu ul.nav.navbar-nav");
    protected static final By HOME_NAV_LINK = By.cssSelector("header .navbar-nav a[href='/']");
    protected static final By PRODUCTS_NAV_LINK = By.cssSelector("header .navbar-nav a[href='/products']");
    protected static final By SIGNUP_LOGIN_NAV_LINK = By.cssSelector("header .navbar-nav a[href='/login']");
    protected static final By LOGOUT_NAV_LINK = By.cssSelector("header .navbar-nav a[href='/logout']");
    protected static final By DELETE_ACCOUNT_NAV_LINK = By.cssSelector("header .navbar-nav a[href='/delete_account']");
    protected static final By LOGGED_IN_AS_LINK = By.xpath("//header//ul[contains(@class,'navbar-nav')]//a[contains(., 'Logged in as')]");
    protected static final By LOGGED_IN_USERNAME = By.xpath("//header//ul[contains(@class,'navbar-nav')]//a[contains(., 'Logged in as')]/b");

    protected final WebDriver driver;
    protected final WebDriverWait wait;
    protected final JavascriptExecutor js;

    protected BasePage(WebDriver driver) {
        if (driver == null) {
            throw new IllegalArgumentException("WebDriver khong duoc null khi khoi tao Page Object.");
        }
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(ConfigReader.getExplicitWait()));
        this.js = (JavascriptExecutor) driver;
    }

    // ==================== NAVIGATION & PAGE STATE ====================

    protected void openUrl(String url) {
        try {
            driver.get(url);
        } catch (TimeoutException te) {
            stopPageLoad();
            if (!isExpectedHostAndPathLoaded(url) || !isPageAssetsReady()) {
                LogUtils.warn("Trang tai cham hoac thieu tai nguyen (" + url + "), thu tai lai...");
                try {
                    Thread.sleep(1500);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                }
                try {
                    driver.get(url);
                } catch (TimeoutException te2) {
                    stopPageLoad();
                }
            }
        }
        waitForPageLoaded();
        recoverFromHeavyLoadPage(url);
        hideAds();
    }

    private boolean isPageAssetsReady() {
        try {
            Object ready = js.executeScript(
                    "return typeof window.jQuery !== 'undefined' && document.styleSheets && document.styleSheets.length > 0;");
            return Boolean.TRUE.equals(ready);
        } catch (Exception e) {
            return false;
        }
    }

    protected void recoverFromHeavyLoadPage(String fallbackUrl) {
        for (int attempt = 1; attempt <= 3; attempt++) {
            String bodyText = "";
            try {
                Object res = js.executeScript("return document.body ? document.body.innerText : '';");
                bodyText = res != null ? res.toString().toLowerCase() : "";
            } catch (Exception ignored) {
            }
            if (!bodyText.contains("under heavy load") && !bodyText.contains("queue full")) {
                return;
            }
            LogUtils.warn("Trang bao qua tai (queue full), thu tai lai lan " + attempt + "/3...");
            try {
                Thread.sleep(2500);
            } catch (InterruptedException ie) {
                Thread.currentThread().interrupt();
                return;
            }
            try {
                if (fallbackUrl != null && !fallbackUrl.isBlank()) {
                    driver.get(fallbackUrl);
                } else {
                    driver.navigate().refresh();
                }
            } catch (TimeoutException te) {
                stopPageLoad();
            }
            waitForPageLoaded();
        }
    }

    private void stopPageLoad() {
        try {
            js.executeScript("window.stop();");
        } catch (Exception ignored) {
        }
    }

    private boolean isExpectedHostAndPathLoaded(String targetUrl) {
        try {
            String current = driver.getCurrentUrl();
            if (current == null || current.isBlank()
                    || "data:,".equals(current) || "about:blank".equals(current)) {
                return false;
            }
            URI target = URI.create(targetUrl);
            String host = target.getHost();
            String path = target.getPath();
            boolean hostOk = host == null || current.contains(host);
            boolean pathOk = path == null || path.isEmpty() || "/".equals(path) || current.contains(path);
            return hostOk && pathOk;
        } catch (Exception e) {
            return false;
        }
    }

    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }

    public String getPageTitle() {
        return driver.getTitle();
    }

    protected void waitForPageLoaded() {
        ExpectedCondition<Boolean> pageReady = d -> {
            Object state = ((JavascriptExecutor) d).executeScript("return document.readyState");
            return "complete".equals(state) || "interactive".equals(state);
        };
        wait.until(pageReady);
    }

    public void hideAds() {
        try {
            js.executeScript(HIDE_ADS_SCRIPT);
        } catch (Exception ignored) {
        }
    }

    // ==================== HEADER NAVIGATION SHARED ACROSS PAGES ====================

    public boolean isHeaderVisible() {
        return isElementDisplayed(HEADER_NAV_CONTAINER);
    }

    public HomePage goToHomePage() {
        clickLinkWithVignetteGuard(HOME_NAV_LINK);
        return new HomePage(driver);
    }

    public ProductsPage goToProductsPage() {
        clickLinkWithVignetteGuard(PRODUCTS_NAV_LINK);
        return new ProductsPage(driver);
    }

    public LoginPage goToLoginPage() {
        clickLinkWithVignetteGuard(SIGNUP_LOGIN_NAV_LINK);
        return new LoginPage(driver);
    }

    public LoginPage logout() {
        clickLinkWithVignetteGuard(LOGOUT_NAV_LINK);
        String url = getCurrentUrl();
        if ((url == null || !url.contains("/login")) && isElementDisplayedNow(SIGNUP_LOGIN_NAV_LINK)) {
            return new LoginPage(driver).open();
        }
        return new LoginPage(driver);
    }

    public AccountStatusPage deleteAccount() {
        clickLinkWithVignetteGuard(DELETE_ACCOUNT_NAV_LINK);
        return new AccountStatusPage(driver);
    }

    public boolean isLoggedIn() {
        return isElementDisplayed(LOGGED_IN_AS_LINK);
    }

    public boolean isSignupLoginVisible() {
        return isElementDisplayed(SIGNUP_LOGIN_NAV_LINK);
    }

    public String getLoggedInUsername() {
        return getCleanText(LOGGED_IN_USERNAME);
    }

    // ==================== WAIT HELPERS ====================

    protected WebElement waitForPresence(By locator) {
        return wait.until(ExpectedConditions.presenceOfElementLocated(locator));
    }

    protected WebElement waitForVisibility(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    protected WebElement waitForVisibility(WebElement element) {
        return wait.until(ExpectedConditions.visibilityOf(element));
    }

    protected WebElement waitForClickable(By locator) {
        return wait.until(ExpectedConditions.elementToBeClickable(locator));
    }

    protected WebElement waitForClickable(WebElement element) {
        return wait.until(ExpectedConditions.elementToBeClickable(element));
    }

    protected boolean waitForUrlContains(String fragment) {
        return wait.until(ExpectedConditions.urlContains(fragment));
    }

    // ==================== INTERACTION HELPERS ====================

    protected void scrollToElement(WebElement element) {
        try {
            js.executeScript("arguments[0].scrollIntoView({block: 'center', inline: 'nearest'});", element);
        } catch (Exception ignored) {
        }
    }

    protected void safeClick(By locator) {
        WebElement element = waitForClickable(locator);
        safeClick(element);
    }

    protected void safeClick(WebElement element) {
        hideAds();
        waitForClickable(element);
        scrollToElement(element);
        try {
            element.click();
        } catch (ElementClickInterceptedException ex) {
            hideAds();
            try {
                js.executeScript("arguments[0].click();", element);
            } catch (TimeoutException te) {
                LogUtils.warn("Click JS cham nguong timeout tai trang, dung tai va tiep tuc...");
                stopPageLoad();
            }
        } catch (TimeoutException te) {
            LogUtils.warn("Click kich hoat tai trang cham, dung tai va tiep tuc...");
            stopPageLoad();
        }
    }

    protected void clickLinkWithVignetteGuard(By locator) {
        WebElement link = waitForClickable(locator);
        clickLinkElementWithVignetteGuard(link, link.getAttribute("href"));
    }

    protected void clickLinkWithVignetteGuard(WebElement link) {
        waitForClickable(link);
        clickLinkElementWithVignetteGuard(link, link.getAttribute("href"));
    }

    private void clickLinkElementWithVignetteGuard(WebElement link, String targetHref) {
        String beforeUrl = driver.getCurrentUrl();
        safeClick(link);
        try {
            new WebDriverWait(driver, Duration.ofSeconds(5))
                    .until(d -> !Objects.equals(d.getCurrentUrl(), beforeUrl));
        } catch (TimeoutException ignored) {
        }
        String currentUrl = driver.getCurrentUrl();
        if (targetHref != null && !targetHref.isBlank()
                && (currentUrl == null || currentUrl.contains("#google_vignette") || Objects.equals(currentUrl, beforeUrl))) {
            openUrl(targetHref);
            return;
        }
        waitForPageLoaded();
        recoverFromHeavyLoadPage(targetHref);
        hideAds();
    }

    protected void setText(By locator, String text) {
        WebElement element = waitForVisibility(locator);
        scrollToElement(element);
        element.clear();
        if (text != null && !text.isEmpty()) {
            element.sendKeys(text);
        }
    }

    protected void selectDropdownOption(By locator, String valueOrText) {
        if (valueOrText == null || valueOrText.trim().isEmpty()) {
            return;
        }
        String trimmed = valueOrText.trim();
        WebElement selectEl = waitForPresence(locator);
        scrollToElement(selectEl);
        Select select = new Select(selectEl);
        try {
            select.selectByVisibleText(trimmed);
        } catch (Exception e) {
            select.selectByValue(trimmed);
        }
    }

    protected void setCheckboxOrRadio(By locator, boolean shouldBeSelected) {
        WebElement element = waitForPresence(locator);
        scrollToElement(element);
        if (element.isSelected() != shouldBeSelected) {
            hideAds();
            try {
                element.click();
            } catch (Exception e) {
                js.executeScript("arguments[0].click();", element);
            }
        }
    }

    // ==================== READ & VERIFY HELPERS ====================

    protected String getText(By locator) {
        return waitForVisibility(locator).getText().trim();
    }

    protected String getCleanText(By locator) {
        WebElement element = waitForVisibility(locator);
        return getCleanText(element);
    }

    protected String getCleanText(WebElement element) {
        Object result = js.executeScript(CLEAN_TEXT_SCRIPT, element);
        return result != null ? result.toString().trim() : "";
    }

    protected String getAttribute(By locator, String attributeName) {
        WebElement element = waitForPresence(locator);
        String val = element.getAttribute(attributeName);
        return val != null ? val.trim() : "";
    }

    protected boolean isElementDisplayed(By locator) {
        try {
            return waitForVisibility(locator).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    protected boolean isElementDisplayedNow(By locator) {
        List<WebElement> elements = driver.findElements(locator);
        return !elements.isEmpty() && elements.get(0).isDisplayed();
    }

    protected boolean isImageLoaded(WebElement imgElement) {
        if (imgElement == null || !imgElement.isDisplayed()) {
            return false;
        }
        Object loaded = js.executeScript(
                "return arguments[0].complete && typeof arguments[0].naturalWidth != 'undefined' && arguments[0].naturalWidth > 0;",
                imgElement
        );
        return Boolean.TRUE.equals(loaded);
    }

    protected boolean waitUntilImageVisible(WebElement imgElement, int timeoutSeconds) {
        if (imgElement == null) {
            return false;
        }
        if (isImageLoaded(imgElement)) {
            return true;
        }
        if (Boolean.TRUE.equals(awaitImageLoadState(imgElement, timeoutSeconds))
                && imgElement.isDisplayed()) {
            return true;
        }
        for (int retry = 1; retry <= 2; retry++) {
            try {
                js.executeScript(
                        "var s = arguments[0].src ? arguments[0].src.split('?')[0] : '';"
                        + "if (s) { arguments[0].src = s + '?_r=' + Date.now(); }",
                        imgElement);
                Thread.sleep(500);
            } catch (InterruptedException ie) {
                Thread.currentThread().interrupt();
                break;
            } catch (Exception ignored) {
            }
            if (Boolean.TRUE.equals(awaitImageLoadState(imgElement, 5))
                    && imgElement.isDisplayed()) {
                return true;
            }
        }
        return imgElement.isDisplayed() && isImageLoaded(imgElement);
    }

    private Boolean awaitImageLoadState(WebElement imgElement, int timeoutSeconds) {
        try {
            return new WebDriverWait(driver, Duration.ofSeconds(timeoutSeconds)).until(d -> {
                Object state = js.executeScript(
                        "var img = arguments[0];"
                        + "if (!img.complete) return 'LOADING';"
                        + "return (typeof img.naturalWidth !== 'undefined' && img.naturalWidth > 0) ? 'OK' : 'FAILED';",
                        imgElement);
                if ("LOADING".equals(state)) {
                    return null;
                }
                return "OK".equals(state);
            });
        } catch (Exception e) {
            return Boolean.FALSE;
        }
    }
}
