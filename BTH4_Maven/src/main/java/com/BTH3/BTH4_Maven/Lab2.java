package com.BTH3.BTH4_Maven;

import java.time.Duration;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class Lab2 {

	public static void main(String[] args) {
		WebDriver driver = WebDriverFactory.getChromeDriver();
		try {
			driver.get("http://demo.guru99.com/test/ajax.html");
			WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
			wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(By.name("name")));

			List<WebElement> elements = driver.findElements(By.name("name"));
			System.out.println("Number of elements:" + elements.size());
			for (WebElement element : elements) {
				System.out.println("Radio button text:" + element.getAttribute("value"));
			}
		} finally {
			driver.quit();
		}
	}
}
