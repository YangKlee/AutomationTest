package testSelenium;
import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.support.ui.Select;
import initSelenium.*;
public class testDaotao {
	public static void main(String[] args) throws InterruptedException
	{
		WebDriver chromeDriver = new ChromeWebDriverInit().setUpWebdriver();
		chromeDriver.get("https://daotao.qnu.edu.vn/login");
		Thread.sleep(3000);
		WebElement usernameTextbox = chromeDriver.findElement(By.name("email"));
		WebElement passwordTextbox = chromeDriver.findElement(By.name("password"));
		WebElement loginBtn = chromeDriver.findElement(By.cssSelector("button[type='submit']"));
		usernameTextbox.clear();
		passwordTextbox.clear();
		
		usernameTextbox.sendKeys("4651050044");
		passwordTextbox.sendKeys("Y@ngKlee18072005");
		loginBtn.click();
		
		Thread.sleep(1000);
		chromeDriver.navigate().to("https://daotao.qnu.edu.vn/student/noingoaitrusv");
		Thread.sleep(2000);
		chromeDriver.findElement(By.xpath("//button[contains(.,'Đăng ký')]")).click();
		
		
		WebElement namHocSelectBox = chromeDriver.findElement(By.id("mui-component-select-YearStudy"));
		WebElement hocKySelectBox = chromeDriver.findElement(By.id("mui-component-select-TermID"));
		WebElement quocGiaSelectBox = chromeDriver.findElement(By.xpath("By.xpath(\"//label[text()='Quốc gia']/following-sibling::div//input\")"));
		
		Select namhocSelect = new Select(namHocSelectBox);
		namhocSelect.selectByVisibleText("2024-2025");
	}
}
