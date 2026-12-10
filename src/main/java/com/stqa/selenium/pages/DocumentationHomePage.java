package com.stqa.selenium.pages;

import com.stqa.selenium.utils.LoggerUtil;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

/** The Selenium documentation homepage: https://www.selenium.dev/documentation/ */
public class DocumentationHomePage extends BasePage {

    public static final String URL = "https://www.selenium.dev/documentation/";

    // Left sidebar entries. The site is a Docusaurus docs tree: the "WebDriver"
    // section heading must be expanded before its child links are clickable.
    private final By webDriverSectionLink = By.id("m-documentationwebdriver");
    private final By gettingStartedLink = By.id("m-documentationwebdrivergetting_started");
    private final By bidiLink = By.id("m-documentationwebdriverbidi");

    public DocumentationHomePage(WebDriver driver) {
        super(driver);
    }

    public void open() {
        driver.get(URL);
        LoggerUtil.get().info("Opened documentation homepage: {}", URL);
    }

    /** SEL-01: WebDriver -> Getting Started. */
    public GettingStartedPage goToWebDriverGettingStarted() {
        waitClickable(webDriverSectionLink).click();
        LoggerUtil.get().info("Clicked WebDriver section to expand its sidebar sub-menu");
        clickWhenReady(gettingStartedLink);
        LoggerUtil.get().info("Clicked 'Getting Started' under WebDriver");
        return new GettingStartedPage(driver);
    }

    /** Used by documentation to show the same navigation is reused for the BiDi page (mirrors Cypress CY-01). */
    public void goToWebDriverBidi() {
        waitClickable(webDriverSectionLink).click();
        clickWhenReady(bidiLink);
    }

    /**
     * The sidebar sub-menu is present in the DOM but collapsed until its parent
     * is expanded; a normal click can fail with "element not interactable" the
     * instant after expansion starts. Fall back to a JS click, which is robust
     * against that CSS/JS transition while keeping the test simple to explain.
     */
    private void clickWhenReady(By locator) {
        WebElement element = wait.until(d -> {
            WebElement el = d.findElement(locator);
            return el.isDisplayed() ? el : null;
        });
        try {
            element.click();
        } catch (Exception e) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", element);
        }
    }
}
