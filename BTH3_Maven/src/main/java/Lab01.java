import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedCondition;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
public class Lab01 {

    public static void main(String[] args) {
        WebDriver driver = WebDriverFactory.getChromeDriver();

        // login

        driver.get("https://opensource-demo.orangehrmlive.com/");
       System.out.println("Tiêu đề trang: " + driver.getTitle());
       WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
       WebElement usernametxt = wait.until(
    	        ExpectedConditions.visibilityOfElementLocated(By.xpath("//*[@id=\"app\"]/div[1]/div/div[1]/div/div[2]/div[2]/form/div[1]/div/div[2]/input"))
    	    );
       WebElement passwordtxt = wait.until(
    		    ExpectedConditions.visibilityOfElementLocated(By.name("password"))
    		);

    		wait.until(
    		    ExpectedConditions.elementToBeClickable(
    		    		By.xpath("//*[@id=\"app\"]/div[1]/div/div[1]/div/div[2]/div[2]/form/div[2]/div/div[2]/input")
    		    )
    		).click();
       usernametxt.sendKeys("admin");
       passwordtxt.sendKeys("admin123");
       
       driver.findElement(By.xpath("//*[@id=\"app\"]/div[1]/div/div[1]/div/div[2]/div[2]/form/div[3]/button")).click();
       

   		
    }
            
}