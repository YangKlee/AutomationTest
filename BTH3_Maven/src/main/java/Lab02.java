import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class Lab02 {

	public static void main(String[] args) throws InterruptedException {
        	WebDriver driver = WebDriverFactory.getChromeDriver();
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
            driver.get("https://www.google.com");
            
            Thread.sleep(1000);
            driver.get("https://opensource-demo.orangehrmlive.com/");
           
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
           
	       wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//*[@id=\"app\"]/div[1]/div[1]/aside/nav/div[2]/ul/li[10]/a"))).click();
	       wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("password")))
	       .sendKeys("admin123");
	       
	       wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//*[@id=\"app\"]/div[1]/div[1]/form/div[4]/button[2]"))).click();
	   		
	       // my info
	       wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//*[@id=\"app\"]/div[1]/div[1]/aside/nav/div[2]/ul/li[6]/a"))).click();
	       
	       System.out.println("Tiêu đề trang:" + driver.getTitle());
	    // My Info
	       wait.until(
	           ExpectedConditions.elementToBeClickable(
	               By.xpath("//a[contains(@href, '/pim/viewMyDetails')]")
	           )
	       ).click();

	       // Đợi dữ liệu First Name được tải
	       wait.until(driver1 -> {
	           String value = driver1.findElement(By.name("firstName"))
	                                 .getDomProperty("value");
	           return value != null && !value.trim().isEmpty();
	       });

	       // Lấy thông tin
	       String firstName = driver.findElement(By.name("firstName"))
	                                .getDomProperty("value");

	       String middleName = driver.findElement(By.name("middleName"))
	                                 .getDomProperty("value");

	       String lastName = driver.findElement(By.name("lastName"))
	                               .getDomProperty("value");

	       // In kết quả
	       System.out.println("First Name: " + firstName);
	       System.out.println("Middle Name: " + middleName);
	       System.out.println("Last Name: " + lastName);
	}

}
