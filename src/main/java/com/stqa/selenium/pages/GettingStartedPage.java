package com.stqa.selenium.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** https://www.selenium.dev/documentation/webdriver/getting_started/ */
public class GettingStartedPage extends BasePage {

    public static final String URL_FRAGMENT = "documentation/webdriver/getting_started";

    private final By heading = By.tagName("h1");

    public GettingStartedPage(WebDriver driver) {
        super(driver);
    }

    public String getHeadingText() {
        return waitVisible(heading).getText();
    }
}
