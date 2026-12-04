package com.BTH6.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import com.BTH6.base.BasePage;
import com.BTH6.utils.ConfigReader;

/**
 * Page Object cho bài thực hành xử lý iFrame & Nested iFrame (DemoQA Frames).
 */
public class IFramePage extends BasePage {

    // ==================== LOCATORS ====================
    private final By frame1Locator = By.id("frame1");
    private final By frame2Locator = By.id("frame2");
    private final By sampleHeading = By.id("sampleHeading");
    private final By bodyTag = By.tagName("body");
    private final By childFrameTag = By.tagName("iframe");
    private final By mainHeaderText = By.xpath("//div[@id='framesWrapper']/h1 | //h1");

    public IFramePage(WebDriver driver) {
        super(driver);
    }

    // ==================== BUSINESS METHODS ====================

    public void openFramesPage() {
        openUrl(ConfigReader.get("url.demoqa.frames"));
    }

    public void openNestedFramesPage() {
        openUrl(ConfigReader.get("url.demoqa.nestedframes"));
    }

    public String getFrame1Heading() {
        switchToFrame("frame1");
        String text = getText(sampleHeading);
        switchToDefaultContent();
        return text;
    }

    public String getFrame2Heading() {
        switchToFrame(frame2Locator);
        String text = getText(sampleHeading);
        switchToDefaultContent();
        return text;
    }

    public String getMainPageHeading() {
        switchToDefaultContent();
        return getText(mainHeaderText);
    }

    public String[] readNestedFramesHierarchy() {
        switchToFrame(frame1Locator);
        String parentText = getText(bodyTag);

        switchToFrame(childFrameTag);
        String childText = getText(bodyTag);

        switchToParentFrame();
        String backToParentText = getText(bodyTag);

        switchToDefaultContent();
        String mainText = getText(mainHeaderText);

        return new String[] { parentText, childText, backToParentText, mainText };
    }
}
