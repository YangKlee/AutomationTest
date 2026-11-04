package initSelenium;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;

public class ChromeWebDriverInit implements IDriverInit{
	private WebDriver driver = new ChromeDriver();

	@Override
	public WebDriver setUpWebdriver() {
		driver.manage().window().maximize();
		return driver;
	}
	
	
}
