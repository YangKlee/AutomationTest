package com.BTH3.BTH4_Maven;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class Lab1 {

	public static void main(String[] args) {
		WebDriver driver = WebDriverFactory.getChromeDriver();
		try {
			driver.get("http://demo.guru99.com/test/ajax.html");
			WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
			wait.until(ExpectedConditions.elementToBeClickable(By.id("yes")));

			// Chọn radio "Yes" và nhấn nút Check.
			driver.findElement(By.id("yes")).click();
			driver.findElement(By.id("buttoncheck")).click();
		} finally {
			//driver.quit();
		}
	}

}
