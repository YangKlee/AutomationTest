import java.time.Duration;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

/** Lab04: xu ly radio, checkbox, dropdown don/nhieu va dropdown tuy bien. */
public class Lab03 {
    private final WebDriver driver;
    private final WebDriverWait wait;

    public Lab03(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    public static void main(String[] args) {
        // Truyen chrome hoac edge neu can; mac dinh dung Firefox nhu bai cu.
        WebDriver driver = WebDriverFactory.getDriver(args.length == 0 ? "firefox" : args[0]);
        int failures = 0;
        try {
            driver.manage().window().maximize();
            driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(45));
            Lab03 lab = new Lab03(driver);
            String[] names = { "Radio va checkbox", "Dropdown nhieu lua chon",
                    "Facebook: ngay sinh va gioi tinh", "Mercury Tours: quoc gia",
                    "Trizen: dropdown tuy bien" };
            Runnable[] exercises = { lab::testRadioAndCheckbox, lab::testMultipleSelect,
                    lab::testFacebook, lab::testCountry, lab::testTrizenDropdown };
            for (int i = 0; i < exercises.length; i++) {
                try {
                    exercises[i].run();
                    System.out.println("PASS: " + names[i]);
                } catch (RuntimeException | AssertionError error) {
                    failures++;
                    System.err.println("FAIL: " + names[i] + " - " + error.getMessage());
                }
            }
        } finally {
            driver.quit();
        }
        if (failures > 0) {
            throw new AssertionError("Co " + failures + " bai chua dat. Xem thong bao FAIL o tren.");
        }
    }

    private void testRadioAndCheckbox() {
        driver.get("https://demo.guru99.com/test/radio.html");
        By radioLocator = By.cssSelector("input[type='radio']");
        wait.until(ExpectedConditions.numberOfElementsToBeMoreThan(radioLocator, 1));
        List<WebElement> radios = driver.findElements(radioLocator);
        // Radio cung nhom: chon nut sau phai bo chon nut truoc.
        for (WebElement radio : radios) {
            click(radio);
            for (WebElement other : radios) {
                check(other.isSelected() == other.equals(radio), "Radio khong loai tru lan nhau");
            }
        }
        List<WebElement> boxes = driver.findElements(By.cssSelector("input[type='checkbox']"));
        check(boxes.size() >= 2, "Can it nhat hai checkbox de thu chon doc lap");
        for (WebElement box : boxes) {
            setChecked(box, true);
        }
        setChecked(boxes.get(0), false);
        for (int i = 1; i < boxes.size(); i++) {
            check(boxes.get(i).isSelected(), "Bo chon mot checkbox lam thay doi checkbox khac");
        }
        for (WebElement box : boxes) {
            setChecked(box, false);
        }
    }

    private void testMultipleSelect() {
        driver.get("https://jsbin.com/osebed/2");
        Select fruits = select(By.id("fruits"));
        check(fruits.isMultiple(), "Dropdown fruits phai cho phep chon nhieu");
        check(fruits.getOptions().size() >= 3, "Dropdown fruits khong du lua chon");
        fruits.deselectAll();
        fruits.selectByIndex(0);
        fruits.selectByIndex(1);
        check(fruits.getAllSelectedOptions().size() == 2, "Chua chon du hai loai trai cay");
        fruits.deselectByIndex(0);
        check(fruits.getAllSelectedOptions().size() == 1 && fruits.getOptions().get(1).isSelected(),
                "Bo chon rieng mot muc khong dung");
        fruits.selectByIndex(2);
        check(fruits.getAllSelectedOptions().size() == 2, "Khong them duoc lua chon");
        fruits.deselectAll();
        check(fruits.getAllSelectedOptions().isEmpty(), "deselectAll chua bo het lua chon");
    }

    private void testFacebook() {
        driver.get("https://demo.guru99.com/test/facebook.html");
        // Chon ngay/thang/nam bang value de khong phu thuoc ngon ngu hien thi.
        selectValue(By.name("birthday_day"), "15");
        selectValue(By.name("birthday_month"), "6");
        selectValue(By.name("birthday_year"), "2000");
        WebElement female = wait.until(ExpectedConditions.presenceOfElementLocated(
                By.cssSelector("input[name='sex'][value='1']")));
        WebElement male = driver.findElement(By.cssSelector("input[name='sex'][value='2']"));
        setChecked(female, true);
        setChecked(male, true);
        check(!female.isSelected() && male.isSelected(), "Chon Nam phai bo chon Nu");
    }

    private void testCountry() {
        driver.get("https://demo.guru99.com/test/newtours/register.php");
        Select country = select(By.name("country"));
        check(!country.isMultiple(), "Country phai la dropdown don");
        country.selectByVisibleText("INDIA");
        check("INDIA".equals(country.getFirstSelectedOption().getText().trim()),
                "selectByVisibleText chua chon INDIA");
        country.selectByValue("VIETNAM");
        check("VIETNAM".equals(country.getFirstSelectedOption().getDomAttribute("value")),
                "selectByValue chua chon VIETNAM");
        country.selectByIndex(0);
        check(country.getOptions().get(0).isSelected(), "selectByIndex chua chon muc dau tien");
    }

    private void testTrizenDropdown() {
        driver.get("https://techydevs.com/demos/themes/html/trizen-demo/trizen/index.html");
        // Bootstrap Select dung button va danh sach hien thi; select goc bi an.
        WebElement button = wait.until(d -> {
            for (WebElement candidate : d.findElements(By.cssSelector(".bootstrap-select > button"))) {
                if (candidate.isDisplayed() && candidate.isEnabled()) {
                    return candidate;
                }
            }
            return null;
        });
        WebElement dropdown = button.findElement(By.xpath(".."));
        String previousText = button.getText().trim();
        click(button);
        WebElement option = wait.until(d -> {
            for (WebElement candidate : dropdown.findElements(By.cssSelector(
                    ".dropdown-menu li:not(.disabled):not(.selected) a"))) {
                if (candidate.isDisplayed() && candidate.isEnabled()
                        && !candidate.getText().trim().isEmpty()
                        && !candidate.getText().trim().equals(previousText)) {
                    return candidate;
                }
            }
            return null;
        });
        String expectedText = option.getText().trim();
        click(option);
        wait.until(d -> button.getText().contains(expectedText));
        // Kiem tra ca lua chon tren select goc, ngoai nhan tren button.
        Select underlying = new Select(dropdown.findElement(By.tagName("select")));
        check(expectedText.equals(underlying.getFirstSelectedOption().getText().trim()),
                "Dropdown tuy bien khong cap nhat select goc");
        System.out.println("Trizen da chon: " + expectedText);
    }

    private Select select(By locator) {
        return new Select(wait.until(ExpectedConditions.visibilityOfElementLocated(locator)));
    }

    private void selectValue(By locator, String value) {
        Select dropdown = select(locator);
        dropdown.selectByValue(value);
        check(value.equals(dropdown.getFirstSelectedOption().getDomAttribute("value")),
                "Gia tri dropdown khong dung: " + locator);
    }

    private void setChecked(WebElement element, boolean selected) {
        if (element.isSelected() != selected) {
            click(element);
        }
        wait.until(d -> element.isSelected() == selected);
    }

    private void click(WebElement element) {
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView({block: 'center'});", element);
        wait.until(ExpectedConditions.elementToBeClickable(element)).click();
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
