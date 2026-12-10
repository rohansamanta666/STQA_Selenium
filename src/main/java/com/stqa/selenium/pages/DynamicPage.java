package com.stqa.selenium.pages;

import com.stqa.selenium.utils.LoggerUtil;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

/** https://www.selenium.dev/selenium/web/dynamic.html */
public class DynamicPage extends BasePage {

    public static final String URL = "https://www.selenium.dev/selenium/web/dynamic.html";

    private final By revealButton = By.id("reveal");
    private final By revealedInput = By.id("revealed");

    public DynamicPage(WebDriver driver) {
        super(driver);
    }

    public void open() {
        driver.get(URL);
        LoggerUtil.get().info("Opened dynamic page: {}", URL);
    }

    public DynamicPage clickReveal() {
        waitClickable(revealButton).click();
        LoggerUtil.get().info("Clicked 'Reveal a new input'");
        return this;
    }

    /** The field exists in the DOM from the start but is display:none until reveal() runs its 1s timeout. */
    public DynamicPage waitForRevealedFieldVisible() {
        waitVisible(revealedInput);
        return this;
    }

    public DynamicPage typeIntoRevealedField(String text) {
        WebElement field = driver.findElement(revealedInput);
        field.sendKeys(text);
        LoggerUtil.get().info("Typed '{}' into the revealed field", text);
        return this;
    }

    public String getRevealedFieldValue() {
        return driver.findElement(revealedInput).getAttribute("value");
    }
}
