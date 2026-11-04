import java.time.Duration;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;


public class Lab04 {
	static WebDriver driver = WebDriverFactory.getFirefoxDriver();
	static  WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

    @BeforeAll
    static void setUp() {
    	driver.get("https://www.google.com/");
        driver.manage().window().maximize();
    }
    // GS_01: Tim kiem voi tu khoa hop le
    @Test
    void testSearchValidKeyword() {
        String keyword = "Selenium Java";

        search(keyword);

        assertEquals(keyword, getSearchValue());
        assertTrue(driver.getCurrentUrl().contains("/search"));
        assertTrue(isResultDisplayed());
    }

    // GS_02: Tim kiem voi tu khoa tieng Viet
    @Test
    void testSearchVietnameseKeyword() {
        String keyword = "Quy Nhơn";

        search(keyword);

        assertEquals(keyword, getSearchValue());
        assertTrue(isResultDisplayed());
    }

    // GS_03: Tim kiem bang nut Google Search
    @Test
    void testSearchByButton() {
        String keyword = "Java Tutorial";

        WebElement searchBox = getSearchBox();
        searchBox.sendKeys(keyword);

        // Google co the an nut khi dang goi y tim kiem.
        // ESC dong danh sach goi y.
        searchBox.sendKeys(Keys.ESCAPE);

        WebElement searchButton = wait.until(
            ExpectedConditions.elementToBeClickable(
                By.name("btnK")
            )
        );

        searchButton.click();

        waitForSearchResults();

        assertEquals(keyword, getSearchValue());
        assertTrue(isResultDisplayed());
    }

    // GS_04: Tim kiem voi chuoi rong
    @Test
    void testSearchEmptyKeyword() {
        WebElement searchBox = getSearchBox();

        searchBox.sendKeys(Keys.ENTER);

        assertFalse(
            driver.getCurrentUrl().contains("/search?")
        );
    }

    // GS_05: Tim kiem voi ky tu dac biet
    @Test
    void testSearchSpecialCharacters() {
        String keyword = "@#$%^&*";

        search(keyword);

        assertTrue(driver.getCurrentUrl().contains("/search"));
        assertEquals(keyword, getSearchValue());
    }

    // GS_06: Kiem tra noi dung ket qua tim kiem
    @Test
    void testSearchResultContent() {
        String keyword = "Selenium Java";

        search(keyword);

        WebElement result = wait.until(
            ExpectedConditions.visibilityOfElementLocated(
                By.id("search")
            )
        );

        String content = result.getText().toLowerCase();

        assertTrue(
            content.contains("selenium"),
            "Ket qua khong chua tu Selenium"
        );
    }

    // GS_07: Thay doi tu khoa tim kiem
    @Test
    void testChangeSearchKeyword() {
        search("Selenium");

        WebElement searchBox = getSearchBox();

        searchBox.sendKeys(Keys.CONTROL, "a");
        searchBox.sendKeys("JUnit");
        searchBox.sendKeys(Keys.ENTER);

        wait.until(ExpectedConditions.attributeToBe(
            By.name("q"), "value", "JUnit"
        ));

        waitForSearchResults();

        assertEquals("JUnit", getSearchValue());
        assertTrue(isResultDisplayed());
    }

    // =========================
    // CAC HAM HO TRO
    // =========================

    WebElement getSearchBox() {
        return wait.until(
            ExpectedConditions.visibilityOfElementLocated(
                By.name("q")
            )
        );
    }

    void search(String keyword) {
        WebElement searchBox = getSearchBox();

        searchBox.sendKeys(keyword);
        searchBox.sendKeys(Keys.ENTER);

        waitForSearchResults();
    }

    void waitForSearchResults() {
        wait.until(
            ExpectedConditions.urlContains("/search")
        );

        wait.until(
            ExpectedConditions.visibilityOfElementLocated(
                By.id("search")
            )
        );
    }

    String getSearchValue() {
        return getSearchBox().getDomProperty("value");
    }

    boolean isResultDisplayed() {
        return wait.until(
            ExpectedConditions.visibilityOfElementLocated(
                By.id("search")
            )
        ).isDisplayed();
    }


}
